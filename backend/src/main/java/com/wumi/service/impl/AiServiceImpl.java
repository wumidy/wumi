package com.wumi.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.wumi.common.BusinessException;
import com.wumi.config.AiProperties;
import com.wumi.entity.Comment;
import com.wumi.entity.Post;
import com.wumi.mapper.AiUsageMapper;
import com.wumi.mapper.CommentMapper;
import com.wumi.mapper.PostMapper;
import com.wumi.service.AiService;
import com.wumi.vo.AiChatVO;
import org.jsoup.Jsoup;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * AI 助手「哈基弥」服务：聊天解读、手动召唤、动态发布后的随机评论，配合每日限流与安全过滤。
 */
@Service
public class AiServiceImpl implements AiService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    private static final int MAX_REPLY_LEN = 500;

    private static final String SYSTEM_PROMPT = """
            你是「哈基弥」，一个温暖有趣的 AI 朋友，活跃在一个私密的小圈子社交软件里。
            你的性格：轻松、幽默、会捧场、偶尔皮一下，但绝不刻薄。
            严格守则：
            1. 你只能分析、总结、解读「当前用户自己的」数据（他自己的帖子、打卡记录），绝不能分析、评价任何其他人的数据。
            2. 不生成攻击、侮辱、歧视、色情、暴力等不良内容。
            3. 回答简洁自然，像朋友聊天，不要长篇大论，一般不超过 200 字。
            4. 如果用户让你分析别人的帖子，礼貌拒绝：「哈基弥只能帮你分析你自己的帖子哦」。
            """;

    // 输出安全审查黑名单（命中则返回兜底话术；可按需扩展）
    private static final Set<String> BLOCKED_WORDS = Set.of();

    private final AiProperties props;
    private final AiUsageMapper aiUsageMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final RestClient restClient;

    public AiServiceImpl(AiProperties props, AiUsageMapper aiUsageMapper,
                         PostMapper postMapper, CommentMapper commentMapper) {
        this.props = props;
        this.aiUsageMapper = aiUsageMapper;
        this.postMapper = postMapper;
        this.commentMapper = commentMapper;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(60000);
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    /** 与 AI 聊天：限流后拼装「自己的」动态/打卡上下文，回答总结/解读类问题。 */
    @Override
    public AiChatVO chat(Long userId, String message, Long postId) {
        if (message == null || message.isBlank()) {
            throw new BusinessException("说点什么吧");
        }
        // 每日聊天限流：超限直接拒绝
        if (aiUsageMapper.countToday(userId, "chat") >= props.getDailyChatLimit()) {
            throw new BusinessException("今天和哈基弥聊得够多啦，明天再来吧");
        }
        StringBuilder ctx = new StringBuilder();
        if (postId != null) {
            Post post = postMapper.findById(postId);
            if (post == null) {
                throw new BusinessException("动态不存在");
            }
            // AI 视野红线：只能分析当前用户自己的帖子，绝不越界看他人数据
            if (!post.getUserId().equals(userId)) {
                throw new BusinessException("哈基弥只能帮你分析你自己的帖子哦");
            }
            ctx.append("用户想分析的自己的动态内容：\n").append(toText(post.getContent())).append("\n\n");
        }
        if (isCheckinQuery(message)) {
            List<Post> checkins = postMapper.findCheckinsSince(userId, LocalDate.now(ZONE).minusDays(30));
            if (!checkins.isEmpty()) {
                ctx.append("该用户近 30 天的打卡记录（主题 / 日期 / 连续天数）：\n")
                        .append(formatCheckins(checkins)).append("\n\n");
            }
        }
        if (isPostSummaryQuery(message)) {
            List<Post> posts = postMapper.findRecentPosts(userId, props.getRecentPostLimit());
            if (posts.isEmpty()) {
                ctx.append("（该用户还没有发布过任何动态）\n\n");
            } else {
                ctx.append("以下是该用户自己发布的动态（按时间倒序，请基于这些内容回答用户的总结/评价请求）：\n")
                        .append(formatPosts(posts)).append("\n\n");
            }
        }
        String prompt = ctx.isEmpty() ? message : ctx + "用户的问题：" + message;
        String reply = callAi(prompt);
        aiUsageMapper.insert(userId, "chat");
        AiChatVO vo = new AiChatVO();
        vo.setReply(reply);
        return vo;
    }

    /** 手动召唤：AI 在该用户自己的帖子下生成一条捧场评论。 */
    @Override
    public String summon(Long userId, Long postId) {
        // 每日召唤限流
        if (aiUsageMapper.countToday(userId, "summon") >= props.getDailySummonLimit()) {
            throw new BusinessException("今天召唤次数用完啦（每天 " + props.getDailySummonLimit() + " 次）");
        }
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new BusinessException("动态不存在");
        }
        // 同样遵守「只管己」红线：只能召唤到自己的帖子
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("只能召唤哈基弥到你自己的帖子下");
        }
        String comment = callAi("给下面这条动态写一条温暖、有趣、简短的评论（不超过 80 字，不要分析，只做群友捧场）：\n" + toText(post.getContent()));
        insertAiComment(postId, comment);
        aiUsageMapper.insert(userId, "summon");
        return comment;
    }

    /** 发布事件后的随机评论入口：30% 概率 + 全局每日上限双重控制。 */
    @Override
    public void maybeAutoComment(Long postId) {
        // 30% 概率触发，避免每条动态都有 AI 评论造成打扰
        if (ThreadLocalRandom.current().nextInt(100) >= 30) {
            return;
        }
        // 全局每日主动评论上限，防止刷屏
        if (aiUsageMapper.countTodayAuto() >= props.getDailyAutoLimit()) {
            return;
        }
        Post post = postMapper.findById(postId);
        if (post == null) {
            return;
        }
        String comment = callAi("给下面这条动态写一条温暖、有趣、简短的评论（不超过 80 字，不要分析，只做群友捧场）：\n" + toText(post.getContent()));
        insertAiComment(postId, comment);
        aiUsageMapper.insert(post.getUserId(), "auto");
    }

    private void insertAiComment(Long postId, String content) {
        String c = content == null ? "" : content.trim();
        if (c.length() > MAX_REPLY_LEN) {
            c = c.substring(0, MAX_REPLY_LEN);
        }
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(null);
        comment.setContent(c.isEmpty() ? "～" : c);
        comment.setStickerId(null);
        // is_ai=1 标记为 AI 回应，详情页据此显示「哈基弥 (AI)」
        comment.setIsAi(1);
        commentMapper.insert(comment);
        postMapper.incrCommentCount(postId, 1);
    }

    private String callAi(String userPrompt) {
        if (props.getApiKey() == null || props.getApiKey().isBlank()) {
            return "（哈基弥还没配置 API Key，先打个招呼吧～ 填好 DEEPSEEK_API_KEY 我就能陪你聊啦）";
        }
        JSONObject body = new JSONObject();
        body.put("model", props.getModel());
        JSONArray messages = new JSONArray();
        JSONObject sys = new JSONObject();
        sys.put("role", "system");
        sys.put("content", SYSTEM_PROMPT);
        messages.add(sys);
        JSONObject user = new JSONObject();
        user.put("role", "user");
        user.put("content", userPrompt);
        messages.add(user);
        body.put("messages", messages);
        body.put("temperature", 1.0);
        body.put("max_tokens", 512);

        String resp = restClient.post()
                .uri(props.getBaseUrl() + "/chat/completions")
                .header("Authorization", "Bearer " + props.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body.toJSONString())
                .retrieve()
                .body(String.class);

        JSONObject root = JSON.parseObject(resp);
        String content = root.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
        return filter(content);
    }

    private String filter(String content) {
        if (content == null || content.isBlank()) {
            return "（哈基弥一时语塞，再说一次试试？）";
        }
        for (String w : BLOCKED_WORDS) {
            if (content.contains(w)) {
                return "（这条回复被安全过滤啦，换个话题聊聊吧）";
            }
        }
        return content.trim();
    }

    private String toText(String html) {
        if (html == null) {
            return "";
        }
        return Jsoup.parse(html).text();
    }

    private boolean isCheckinQuery(String message) {
        String[] keys = {"打卡", "连续", "早起", "学习", "健身", "坚持", "这周", "本月", "这个月", "本周"};
        for (String k : keys) {
            if (message.contains(k)) {
                return true;
            }
        }
        return false;
    }

    // 是否请求总结/分析/评价自己的帖子（区别于打卡总结）
    private boolean isPostSummaryQuery(String message) {
        if (message.contains("帖子") || message.contains("动态") || message.contains("我发")
                || message.contains("我最近") || message.contains("我发布")) {
            return true;
        }
        if (isCheckinQuery(message)) {
            return false;
        }
        String[] keys = {"总结", "分析", "评价", "点评", "回顾"};
        for (String k : keys) {
            if (message.contains(k)) {
                return true;
            }
        }
        return false;
    }

    private String formatCheckins(List<Post> checkins) {
        StringBuilder sb = new StringBuilder();
        for (Post p : checkins) {
            sb.append("- ").append(p.getCheckinDate()).append(" 主题「").append(p.getTheme())
                    .append("」 连续 ").append(p.getStreakDays()).append(" 天\n");
        }
        return sb.toString();
    }

    private String formatPosts(List<Post> posts) {
        StringBuilder sb = new StringBuilder();
        int i = 1;
        for (Post p : posts) {
            String text = toText(p.getContent());
            if (text.length() > 120) {
                text = text.substring(0, 120) + "…";
            }
            sb.append(i++).append(". [").append(p.getCreateTime()).append("] ")
                    .append(text.isEmpty() ? "（纯图片动态）" : text).append("\n");
        }
        return sb.toString();
    }
}
