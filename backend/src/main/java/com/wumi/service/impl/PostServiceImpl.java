package com.wumi.service.impl;

import com.wumi.common.BusinessException;
import com.wumi.common.PostPublishedEvent;
import com.wumi.common.UserContext;
import com.wumi.dto.PostImageRequest;
import com.wumi.dto.PostRequest;
import com.wumi.entity.Post;
import com.wumi.entity.PostMedia;
import com.wumi.entity.User;
import com.wumi.mapper.CircleMemberMapper;
import com.wumi.mapper.CommentMapper;
import com.wumi.mapper.FriendshipMapper;
import com.wumi.mapper.LikeMapper;
import com.wumi.mapper.MentionMapper;
import com.wumi.mapper.PostCircleMapper;
import com.wumi.mapper.PostMapper;
import com.wumi.mapper.PostMediaMapper;
import com.wumi.mapper.QuoteMapper;
import com.wumi.mapper.UserMapper;
import com.wumi.service.NotificationService;
import com.wumi.service.OssService;
import com.wumi.service.PostService;
import com.wumi.vo.CommentVO;
import com.wumi.vo.FeedVO;
import com.wumi.vo.PostDetailVO;
import com.wumi.vo.PostImageVO;
import com.wumi.vo.PostVO;
import com.wumi.vo.PublishResultVO;
import com.wumi.vo.QuotedPostVO;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class PostServiceImpl implements PostService {

    private static final int MAX_IMAGES = 9;
    private static final int MAX_LIMIT = 50;
    private static final int MAX_CONTENT_LENGTH = 5000;
    private static final Safelist CONTENT_SAFELIST = new Safelist()
            .addTags("p", "h1", "h2", "h3", "br", "b", "strong", "i", "em", "u", "s", "strike",
                    "ol", "ul", "li", "blockquote", "hr", "a")
            .addAttributes("a", "href", "target")
            .addProtocols("a", "href", "http", "https");
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private final PostMapper postMapper;
    private final PostMediaMapper postMediaMapper;
    private final UserMapper userMapper;
    private final OssService ossService;
    private final LikeMapper likeMapper;
    private final CommentMapper commentMapper;
    private final FriendshipMapper friendshipMapper;
    private final CircleMemberMapper circleMemberMapper;
    private final PostCircleMapper postCircleMapper;
    private final MentionMapper mentionMapper;
    private final QuoteMapper quoteMapper;
    private final NotificationService notificationService;
    private final ApplicationEventPublisher applicationEventPublisher;

    public PostServiceImpl(PostMapper postMapper, PostMediaMapper postMediaMapper, UserMapper userMapper,
                           OssService ossService, LikeMapper likeMapper, CommentMapper commentMapper,
                           FriendshipMapper friendshipMapper, CircleMemberMapper circleMemberMapper,
                           PostCircleMapper postCircleMapper, MentionMapper mentionMapper,
                           QuoteMapper quoteMapper, NotificationService notificationService,
                           ApplicationEventPublisher applicationEventPublisher) {
        this.postMapper = postMapper;
        this.postMediaMapper = postMediaMapper;
        this.userMapper = userMapper;
        this.ossService = ossService;
        this.likeMapper = likeMapper;
        this.commentMapper = commentMapper;
        this.friendshipMapper = friendshipMapper;
        this.circleMemberMapper = circleMemberMapper;
        this.postCircleMapper = postCircleMapper;
        this.mentionMapper = mentionMapper;
        this.quoteMapper = quoteMapper;
        this.notificationService = notificationService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    @Transactional
    public PublishResultVO publish(PostRequest req) {
        Long userId = UserContext.getRequired();
        String content = normalizeContent(req.getContent());
        List<PostImageRequest> images = req.getImages() == null ? List.of() : req.getImages();
        if (content == null && images.isEmpty()) {
            throw new BusinessException("正文和图片不能同时为空");
        }
        if (images.size() > MAX_IMAGES) {
            throw new BusinessException("图片最多 9 张");
        }
        int visibility = req.getVisibility() == null ? 3 : req.getVisibility();
        if (visibility < 0 || visibility > 3) {
            throw new BusinessException("可见性不合法");
        }
        boolean featured = Boolean.TRUE.equals(req.getFeatured());
        boolean announcement = Boolean.TRUE.equals(req.getAnnouncement());
        if ((featured || announcement) && !isAdmin(userId)) {
            throw new BusinessException("仅管理员可发布精品/公告");
        }
        if (featured || announcement) {
            visibility = 3;
        }
        List<Long> circleIds = validateCircles(visibility, req.getCircleIds(), userId);
        int type = req.getType() == null ? 0 : req.getType();
        Post post = new Post();
        post.setUserId(userId);
        post.setType(type);
        post.setContent(content);
        post.setVisibility(visibility);
        post.setIsFeatured(featured ? 1 : 0);
        post.setIsAnnouncement(announcement ? 1 : 0);
        post.setImageCount(images.size());
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setIsEdited(0);
        post.setCheckinStatus(0);
        int streakDays = 0;
        if (type == 1) {
            streakDays = applyCheckin(post, userId, req.getTheme());
            if (Boolean.TRUE.equals(req.getFinish())) {
                post.setCheckinStatus(1);
            }
        }
        postMapper.insert(post);
        saveMedia(post.getId(), images);
        saveCircles(post.getId(), circleIds);
        processMentions(post, userId, req.getMentions());
        processQuotes(post, userId, req.getQuotes());
        PublishResultVO vo = new PublishResultVO();
        vo.setId(post.getId());
        if (type == 1) {
            vo.setStreakDays(streakDays);
        }
        applicationEventPublisher.publishEvent(new PostPublishedEvent(post.getId()));
        return vo;
    }

    // 打卡：校验主题、防刷、计算连续天数、写入打卡日期，返回连续天数
    private int applyCheckin(Post post, Long userId, String theme) {
        if (theme == null || theme.isBlank()) {
            throw new BusinessException("请填写打卡主题");
        }
        theme = theme.trim();
        post.setTheme(theme);
        LocalDate today = LocalDate.now(ZONE);
        if (postMapper.countTodayCheckin(userId, theme, today) > 0) {
            throw new BusinessException("今天已打卡过「" + theme + "」，明天再来吧");
        }
        Integer yesterday = postMapper.findYesterdayStreak(userId, theme, today.minusDays(1));
        int streakDays = yesterday == null ? 1 : yesterday + 1;
        post.setStreakDays(streakDays);
        post.setCheckinDate(today);
        return streakDays;
    }

    // 处理 @ 提及：去重、禁止 @ 自己、仅好友、写表、按可见性发通知
    private void processMentions(Post post, Long userId, List<Long> mentions) {
        if (mentions == null || mentions.isEmpty()) {
            return;
        }
        Set<Long> unique = new LinkedHashSet<>();
        for (Long m : mentions) {
            if (m != null) {
                unique.add(m);
            }
        }
        if (unique.contains(userId)) {
            throw new BusinessException("不能 @ 自己");
        }
        for (Long mentionedId : unique) {
            User mentioned = userMapper.findById(mentionedId);
            if (mentioned == null) {
                throw new BusinessException("被提及的用户不存在");
            }
            boolean isFriend = friendshipMapper.isDirectFriend(userId, mentionedId) > 0
                    || circleMemberMapper.hasCommonCircle(userId, mentionedId) > 0;
            if (!isFriend) {
                throw new BusinessException("只能 @ 好友");
            }
            mentionMapper.insert(post.getId(), null, mentionedId);
            if (canView(post, mentionedId)) {
                notificationService.notifyMention(post.getId(), userId, mentionedId);
            } else {
                notificationService.notifyMentionDenied(post.getId(), userId, mentionedId);
            }
        }
    }

    // 处理 # 引用：去重、校验发帖人有权看原帖、写表
    private void processQuotes(Post post, Long userId, List<Long> quotes) {
        if (quotes == null || quotes.isEmpty()) {
            return;
        }
        Set<Long> unique = new LinkedHashSet<>();
        for (Long q : quotes) {
            if (q != null) {
                unique.add(q);
            }
        }
        for (Long quotedId : unique) {
            Post quoted = postMapper.findById(quotedId);
            if (quoted == null) {
                throw new BusinessException("被引用的帖子不存在");
            }
            if (!canView(quoted, userId)) {
                throw new BusinessException("无权引用该帖子");
            }
            quoteMapper.insert(post.getId(), quotedId);
        }
    }

    // 组装引用卡片：实时鉴权（查看者无权看原帖则只提示「无权查看」，连摘要都不泄露）
    private List<QuotedPostVO> buildQuoteCards(Long postId) {
        Long viewer = UserContext.getRequired();
        List<Long> quotedIds = quoteMapper.findQuotedPostIds(postId);
        List<QuotedPostVO> cards = new ArrayList<>();
        for (Long quotedId : quotedIds) {
            QuotedPostVO card = new QuotedPostVO();
            card.setId(quotedId);
            Post quoted = postMapper.findById(quotedId);
            if (quoted == null) {
                card.setStatus(2);
            } else if (!canView(quoted, viewer)) {
                card.setStatus(1);
            } else {
                card.setStatus(0);
                User author = userMapper.findById(quoted.getUserId());
                card.setUsername(author == null ? "" : (author.getDisplayName() != null && !author.getDisplayName().isEmpty() ? author.getDisplayName() : author.getUsername()));
                card.setAvatar(author == null ? null : signAvatar(author.getAvatar()));
                card.setExcerpt(excerpt(quoted.getContent()));
                card.setThumbUrl(firstThumb(quotedId));
            }
            cards.add(card);
        }
        return cards;
    }

    private String excerpt(String html) {
        if (html == null) {
            return "";
        }
        String text = Jsoup.parse(html).text();
        return text.length() > 80 ? text.substring(0, 80) + "…" : text;
    }

    private String firstThumb(Long postId) {
        List<PostMedia> media = postMediaMapper.findByPostId(postId);
        for (PostMedia m : media) {
            if (m.getType() != null && m.getType() == 0 && m.getThumbUrl() != null) {
                return ossService.signUrl(m.getThumbUrl());
            }
        }
        return null;
    }

    @Override
    @Transactional
    public void update(Long postId, PostRequest req) {
        Long userId = UserContext.getRequired();
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new BusinessException("动态不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("只能编辑自己的动态");
        }
        String content = normalizeContent(req.getContent());
        List<PostImageRequest> images = req.getImages() == null ? List.of() : req.getImages();
        if (content == null && images.isEmpty()) {
            throw new BusinessException("正文和图片不能同时为空");
        }
        if (images.size() > MAX_IMAGES) {
            throw new BusinessException("图片最多 9 张");
        }
        int visibility = req.getVisibility() == null ? 3 : req.getVisibility();
        if (visibility < 0 || visibility > 3) {
            throw new BusinessException("可见性不合法");
        }
        boolean featured = req.getFeatured() != null ? req.getFeatured() : post.getIsFeatured() == 1;
        boolean announcement = req.getAnnouncement() != null ? req.getAnnouncement() : post.getIsAnnouncement() == 1;
        if ((featured || announcement) && !isAdmin(userId)) {
            throw new BusinessException("仅管理员可发布精品/公告");
        }
        if (featured || announcement) {
            visibility = 3;
        }
        List<Long> circleIds = validateCircles(visibility, req.getCircleIds(), userId);
        List<PostMedia> oldMedia = postMediaMapper.findByPostId(postId);
        for (PostMedia m : oldMedia) {
            ossService.deleteObject(m.getUrl());
        }
        postMediaMapper.deleteByPostId(postId);
        saveMedia(postId, images);
        postCircleMapper.deleteByPostId(postId);
        saveCircles(postId, circleIds);
        postMapper.update(postId, content, visibility, images.size(), featured ? 1 : 0, announcement ? 1 : 0);
    }

    @Override
    @Transactional
    public void delete(Long postId) {
        Long userId = UserContext.getRequired();
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new BusinessException("动态不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己的动态");
        }
        deletePostInternal(postId);
    }

    @Override
    @Transactional
    public void adminDelete(Long postId) {
        if (postMapper.findById(postId) == null) {
            throw new BusinessException("动态不存在");
        }
        deletePostInternal(postId);
    }

    private void deletePostInternal(Long postId) {
        List<PostMedia> media = postMediaMapper.findByPostId(postId);
        for (PostMedia m : media) {
            ossService.deleteObject(m.getUrl());
        }
        postMediaMapper.deleteByPostId(postId);
        postCircleMapper.deleteByPostId(postId);
        postMapper.delete(postId);
    }

    @Override
    public FeedVO feed(String view, Long circleId, Long targetUserId, String cursor, int limit) {
        Long userId = UserContext.getRequired();
        int limitClamped = Math.min(Math.max(limit, 1), MAX_LIMIT);
        int fetch = limitClamped + 1;
        LocalDateTime cursorTime = null;
        Long cursorId = null;
        if (cursor != null && !cursor.isEmpty()) {
            try {
                long[] c = decodeCursor(cursor);
                cursorTime = toLocalDateTime(c[0]);
                cursorId = c[1];
            } catch (Exception ignore) {
                // 游标非法时按首屏处理
            }
        }
        List<Post> posts;
        switch (view) {
            case "self" -> posts = postMapper.findSelf(userId, cursorTime, cursorId, fetch);
            case "friends" -> posts = postMapper.findFriends(userId, cursorTime, cursorId, fetch);
            case "circle" -> {
                if (circleId == null || circleMemberMapper.isMember(circleId, userId) == 0) {
                    throw new BusinessException("你不是该圈子成员");
                }
                posts = postMapper.findCircle(circleId, cursorTime, cursorId, fetch);
            }
            case "profile" -> {
                if (targetUserId == null || targetUserId.equals(userId)) {
                    posts = postMapper.findUserPosts(userId, cursorTime, cursorId, fetch);
                } else {
                    posts = postMapper.findHomePosts(targetUserId, userId, cursorTime, cursorId, fetch);
                }
            }
            case "featured" -> posts = postMapper.findFeatured(cursorTime, cursorId, fetch);
            case "square" -> {
                if (cursorTime != null) {
                    posts = postMapper.findSquareBefore(cursorTime, cursorId, fetch);
                } else {
                    posts = postMapper.findSquare(fetch);
                }
            }
            default -> throw new BusinessException("该视图暂未开放");
        }
        boolean hasMore = posts.size() > limitClamped;
        List<Post> page = hasMore ? posts.subList(0, limitClamped) : posts;
        List<PostVO> list = new ArrayList<>();
        for (Post p : page) {
            list.add(toPostVO(p));
        }
        FeedVO vo = new FeedVO();
        vo.setList(list);
        vo.setNextCursor(hasMore ? encodeCursor(page.get(page.size() - 1)) : null);
        if ("square".equals(view) && cursorTime == null) {
            Post ann = postMapper.findLatestAnnouncement();
            if (ann != null) {
                vo.setAnnouncement(toPostVO(ann));
            }
        }
        return vo;
    }

    @Override
    public FeedVO checkinFeed(String cursor, int limit) {
        Long userId = UserContext.getRequired();
        int limitClamped = Math.min(Math.max(limit, 1), MAX_LIMIT);
        int fetch = limitClamped + 1;
        LocalDateTime cursorTime = null;
        Long cursorId = null;
        if (cursor != null && !cursor.isEmpty()) {
            try {
                long[] c = decodeCursor(cursor);
                cursorTime = toLocalDateTime(c[0]);
                cursorId = c[1];
            } catch (Exception ignore) {
            }
        }
        List<Post> posts = postMapper.findCheckins(userId, cursorTime, cursorId, fetch);
        boolean hasMore = posts.size() > limitClamped;
        List<Post> page = hasMore ? posts.subList(0, limitClamped) : posts;
        List<PostVO> list = new ArrayList<>();
        for (Post p : page) {
            list.add(toPostVO(p));
        }
        FeedVO vo = new FeedVO();
        vo.setList(list);
        vo.setNextCursor(hasMore ? encodeCursor(page.get(page.size() - 1)) : null);
        return vo;
    }

    @Override
    public PostDetailVO detail(Long postId) {
        Long userId = UserContext.getRequired();
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new BusinessException("动态不存在");
        }
        if (!canView(post, userId)) {
            throw new BusinessException("无权查看该动态");
        }
        PostDetailVO vo = new PostDetailVO();
        vo.setPost(toPostVO(post));
        vo.setLikeNames(likeMapper.findTopNames(postId));
        List<CommentVO> comments = commentMapper.findByPostId(postId);
        for (CommentVO c : comments) {
            if (c.getIsAi() != null && c.getIsAi() == 1) {
                c.setUsername("哈基弥 (AI)");
                c.setAvatar(null);
            } else {
                c.setAvatar(signAvatar(c.getAvatar()));
            }
            c.setMentions(mentionMapper.findByCommentId(c.getId()));
            if (c.getStickerUrl() != null && !c.getStickerUrl().isEmpty()) {
                c.setStickerUrl(ossService.signUrl(c.getStickerUrl()));
            }
        }
        vo.setComments(comments);
        return vo;
    }

    @Override
    public PostVO getPostVO(Long postId) {
        Post post = postMapper.findById(postId);
        return post == null ? null : toPostVO(post);
    }

    @Override
    @Transactional
    public void unfeature(Long postId) {
        Long userId = UserContext.getRequired();
        if (!isAdmin(userId)) {
            throw new BusinessException("仅管理员可取消精品");
        }
        if (postMapper.findById(postId) == null) {
            throw new BusinessException("动态不存在");
        }
        postMapper.clearFeatured(postId);
    }

    @Override
    @Transactional
    public void unannounce(Long postId) {
        Long userId = UserContext.getRequired();
        if (!isAdmin(userId)) {
            throw new BusinessException("仅管理员可取消公告");
        }
        if (postMapper.findById(postId) == null) {
            throw new BusinessException("动态不存在");
        }
        postMapper.clearAnnouncement(postId);
    }

    private boolean isAdmin(Long userId) {
        User user = userMapper.findById(userId);
        return user != null && user.getIsAdmin() != null && user.getIsAdmin() == 1;
    }

    @Override
    public boolean canView(Long postId) {
        Long userId = UserContext.getRequired();
        Post post = postMapper.findById(postId);
        return post != null && canView(post, userId);
    }

    @Override
    public boolean canView(Long postId, Long userId) {
        Post post = postMapper.findById(postId);
        return post != null && canView(post, userId);
    }

    private boolean canView(Post post, Long userId) {
        int v = post.getVisibility();
        if (v == 3) {
            return true;
        }
        if (post.getUserId().equals(userId)) {
            return true;
        }
        if (v == 0) {
            return false;
        }
        if (v == 1) {
            return friendshipMapper.isDirectFriend(userId, post.getUserId()) > 0
                    || circleMemberMapper.hasCommonCircle(userId, post.getUserId()) > 0;
        }
        return postCircleMapper.isViewerInCircles(post.getId(), userId) > 0;
    }

    private List<Long> validateCircles(int visibility, List<Long> circleIds, Long userId) {
        if (visibility != 2) {
            return List.of();
        }
        if (circleIds == null || circleIds.isEmpty()) {
            throw new BusinessException("请选择至少一个圈子");
        }
        for (Long cid : circleIds) {
            if (circleMemberMapper.isMember(cid, userId) == 0) {
                throw new BusinessException("只能选择已加入的圈子");
            }
        }
        return circleIds;
    }

    private void saveCircles(Long postId, List<Long> circleIds) {
        for (Long cid : circleIds) {
            postCircleMapper.insert(postId, cid);
        }
    }

    private PostVO toPostVO(Post post) {
        User author = userMapper.findById(post.getUserId());
        PostVO vo = new PostVO();
        vo.setId(post.getId());
        vo.setUserId(post.getUserId());
        vo.setUsername(author == null ? "" : (author.getDisplayName() != null && !author.getDisplayName().isEmpty() ? author.getDisplayName() : author.getUsername()));
        vo.setAvatar(author == null ? null : signAvatar(author.getAvatar()));
        vo.setContent(post.getContent());
        vo.setVisibility(post.getVisibility());
        vo.setImageCount(post.getImageCount());
        vo.setLikeCount(post.getLikeCount());
        vo.setCommentCount(post.getCommentCount());
        vo.setIsFeatured(post.getIsFeatured());
        vo.setIsAnnouncement(post.getIsAnnouncement());
        vo.setType(post.getType());
        vo.setTheme(post.getTheme());
        vo.setStreakDays(post.getStreakDays());
        vo.setCheckinStatus(post.getCheckinStatus());
        vo.setMentions(mentionMapper.findByPostId(post.getId()));
        vo.setQuotes(buildQuoteCards(post.getId()));
        if (post.getVisibility() != null && post.getVisibility() == 2) {
            vo.setCircleIds(postCircleMapper.findCircleIds(post.getId()));
            vo.setCircleNames(postCircleMapper.findCircleNames(post.getId()));
        }
        vo.setCreateTime(post.getCreateTime());
        List<PostMedia> media = postMediaMapper.findByPostId(post.getId());
        List<PostImageVO> imgs = new ArrayList<>();
        for (PostMedia m : media) {
            PostImageVO img = new PostImageVO();
            img.setUrl(ossService.signUrl(m.getUrl()));
            img.setThumbUrl(ossService.signUrl(m.getThumbUrl()));
            img.setKey(m.getUrl());
            imgs.add(img);
        }
        vo.setImages(imgs);
        return vo;
    }

    private void saveMedia(Long postId, List<PostImageRequest> images) {
        int order = 0;
        for (PostImageRequest img : images) {
            if (img.getKey() == null || img.getKey().isEmpty()) {
                continue;
            }
            PostMedia media = new PostMedia();
            media.setPostId(postId);
            media.setType(0);
            media.setUrl(img.getKey());
            media.setThumbUrl(img.getKey());
            media.setSortOrder(order++);
            postMediaMapper.insert(media);
        }
    }

    private String normalizeContent(String rawContent) {
        if (rawContent == null) {
            return null;
        }
        String cleaned = Jsoup.clean(rawContent, CONTENT_SAFELIST);
        String text = Jsoup.parse(cleaned).text().trim();
        if (text.isEmpty()) {
            return null;
        }
        if (text.length() > MAX_CONTENT_LENGTH) {
            throw new BusinessException("正文不能超过 " + MAX_CONTENT_LENGTH + " 字");
        }
        return cleaned;
    }

    private String signAvatar(String avatar) {
        return (avatar == null || avatar.isEmpty()) ? avatar : ossService.signUrl(avatar);
    }

    private String encodeCursor(Post post) {
        long millis = post.getCreateTime().atZone(ZONE).toInstant().toEpochMilli();
        return millis + "_" + post.getId();
    }

    private long[] decodeCursor(String cursor) {
        String[] parts = cursor.split("_");
        return new long[]{Long.parseLong(parts[0]), Long.parseLong(parts[1])};
    }

    private LocalDateTime toLocalDateTime(long millis) {
        return Instant.ofEpochMilli(millis).atZone(ZONE).toLocalDateTime();
    }
}
