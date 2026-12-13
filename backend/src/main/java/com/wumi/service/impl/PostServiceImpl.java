package com.wumi.service.impl;

import com.wumi.common.BusinessException;
import com.wumi.common.PostPublishedEvent;
import com.wumi.common.UserContext;
import com.wumi.dto.PostImageRequest;
import com.wumi.dto.PostRequest;
import com.wumi.dto.VideoLink;
import com.wumi.mapper.PostCleanupMapper;
import com.wumi.mapper.NotificationMapper;
import com.wumi.mapper.FavoriteMapper;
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

import java.net.URI;
import java.util.Map;
import java.util.HashMap;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 动态服务：发布/编辑/删除、四档可见性过滤、Feed 与打卡，是可见性与引用体系的业务核心。
 */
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
    private final FavoriteMapper favoriteMapper;
    private final PostCleanupMapper cleanup;
    private final NotificationMapper notifications;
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
                           FavoriteMapper favoriteMapper, PostCleanupMapper cleanup, NotificationMapper notifications,
                           ApplicationEventPublisher applicationEventPublisher) {
        this.postMapper = postMapper;
        this.postMediaMapper = postMediaMapper;
        this.userMapper = userMapper;
        this.ossService = ossService;
        this.likeMapper = likeMapper;
        this.favoriteMapper = favoriteMapper;
        this.cleanup = cleanup;
        this.notifications = notifications;
        this.commentMapper = commentMapper;
        this.friendshipMapper = friendshipMapper;
        this.circleMemberMapper = circleMemberMapper;
        this.postCircleMapper = postCircleMapper;
        this.mentionMapper = mentionMapper;
        this.quoteMapper = quoteMapper;
        this.notificationService = notificationService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /** 发布动态：校验可见性/精品公告权限、计算打卡连续天数、保存媒体/圈子/@提及/#引用，最后发布事件触发 AI。 */
    @Override
    @Transactional
    public PublishResultVO publish(PostRequest req) {
        Long userId = UserContext.getRequired();
        String content = normalizeContent(req.getContent());
        int visibility = req.getVisibility() == null ? 3 : req.getVisibility();
        if (visibility < 0 || visibility > 3) {
            throw new BusinessException("可见性不合法");
        }
        boolean featured = Boolean.TRUE.equals(req.getFeatured());
        boolean announcement = Boolean.TRUE.equals(req.getAnnouncement());
        if ((featured || announcement) && !isAdmin(userId)) {
            throw new BusinessException("仅管理员可发布精品/公告");
        }
        // 精品/公告强制广场可见（公告只在广场置顶展示）
        if (featured || announcement) {
            visibility = 3;
        }
        List<Long> circleIds = validateCircles(visibility, req.getCircleIds(), userId);
        List<PostMedia> media = prepareMedia(req, content, List.of(), featured, announcement, userId);
        int type = req.getType() == null ? 0 : req.getType();
        Post post = new Post();
        post.setUserId(userId);
        post.setType(type);
        post.setContent(content);
        post.setVisibility(visibility);
        post.setIsFeatured(featured ? 1 : 0);
        post.setIsAnnouncement(announcement ? 1 : 0);
        post.setImageCount(imageCount(media));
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
        if (announcement) notifications.announce(userId, post.getId());
        saveMedia(post.getId(), media);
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

    /** 编辑动态：重建媒体与圈子关联（旧媒体先删 OSS），仅本人可操作。 */
    @Override
    @Transactional
    public void update(Long postId, PostRequest req) {
        Long userId = UserContext.getRequired();
        Post post = postMapper.lockById(postId);
        if (post == null) {
            throw new BusinessException("动态不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("只能编辑自己的动态");
        }
        String content = normalizeContent(req.getContent());
        int visibility = req.getVisibility() == null ? post.getVisibility() : req.getVisibility();
        if (visibility < 0 || visibility > 3) {
            throw new BusinessException("可见性不合法");
        }
        boolean featured = req.getFeatured() != null ? req.getFeatured() : post.getIsFeatured() == 1;
        boolean announcement = req.getAnnouncement() != null ? req.getAnnouncement() : post.getIsAnnouncement() == 1;
        if ((featured || announcement) && !isAdmin(userId)) {
            throw new BusinessException("仅管理员可发布精品/公告");
        }
        // 精品/公告强制广场可见（公告只在广场置顶展示）
        if (featured || announcement) {
            visibility = 3;
        }
        List<Long> requestedCircles = req.getCircleIds();
        if (visibility == 2 && requestedCircles == null) requestedCircles = postCircleMapper.findCircleIds(postId);
        List<Long> circleIds = validateCircles(visibility, requestedCircles, userId);
        List<PostMedia> oldMedia = postMediaMapper.findByPostId(postId);
        List<PostMedia> media = prepareMedia(req, content, oldMedia, featured, announcement, userId);
        if (req.getImages() != null || req.getVideos() != null) {
            postMediaMapper.deleteByPostId(postId);
            saveMedia(postId, media);
            deleteRemovedImages(oldMedia, media);
        }
        postCircleMapper.deleteByPostId(postId);
        saveCircles(postId, circleIds);
        postMapper.update(postId, content, visibility, imageCount(media), featured ? 1 : 0, announcement ? 1 : 0);
        if (announcement) {
            cleanup.clearFavorites(postId);
            if (post.getIsAnnouncement() == 0) notifications.announce(userId, postId);
        } else if (post.getIsAnnouncement() == 1) {
            cleanup.clearAnnouncements(postId);
        }
        if (visibility != 3) {
            post.setVisibility(visibility);
            pruneInteractions(post);
        }
    }

    private void pruneInteractions(Post post) {
        Long id = post.getId();
        boolean removedLike = false;
        for (Long user : cleanup.participants(id)) {
            if (canView(post, user)) continue;
            removedLike |= likeMapper.delete(id, user) > 0;
            favoriteMapper.delete(id, user);
            cleanup.removeComments(id, user);
            cleanup.removeNotices(id, user);
        }
        cleanup.recount(id);
        if (!removedLike) return;
        List<Long> actors = cleanup.otherLikes(id, post.getUserId());
        Long notice = actors.isEmpty() ? null : cleanup.latestLikeNotice(id);
        cleanup.clearLikes(id, notice);
        if (notice != null) {
            User actor = userMapper.findById(actors.get(0));
            String name = actor == null ? "用户" : actor.getUsername();
            String count = actors.size() == 1 ? "" : " 等 " + actors.size() + " 人";
            cleanup.reviseLike(notice, actors.get(0), name + count + "赞了你的动态");
        }
    }

    /** 删除自己的动态（硬删除，级联删除媒体/圈子关联与 OSS 图片）。 */
    @Override
    @Transactional
    public void delete(Long postId) {
        Long userId = UserContext.getRequired();
        Post post = postMapper.lockById(postId);
        if (post == null) {
            throw new BusinessException("动态不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己的动态");
        }
        deletePostInternal(postId);
    }

    /** 管理员删除任意动态，复用级联删除逻辑。 */
    @Override
    @Transactional
    public void adminDelete(Long postId) {
        if (postMapper.lockById(postId) == null) {
            throw new BusinessException("动态不存在");
        }
        deletePostInternal(postId);
    }

    private void deletePostInternal(Long postId) {
        List<PostMedia> media = postMediaMapper.findByPostId(postId);
        postMediaMapper.deleteByPostId(postId);
        deleteRemovedImages(media, List.of());
        postCircleMapper.deleteByPostId(postId);
        cleanup.clearNotifications(postId);
        cleanup.clearFavorites(postId);
        cleanup.clearPostLikes(postId);
        cleanup.clearMentions(postId);
        cleanup.clearQuotes(postId);
        cleanup.clearComments(postId);
        postMapper.delete(postId);
    }

    /** Feed 主入口：按视图（self/friends/circle/profile/featured/square）分派，使用(创建时间,id)复合游标分页。 */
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

    /** 我的打卡记录 Feed（type=1）。 */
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

    /** 动态详情：可见性校验后组装点赞人、回应（含 AI 回应与 @提及、表情包加签）。 */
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

    /** 组装单个动态 VO（供收藏列表等复用），可见性由调用方控制。 */
    @Override
    public PostVO getPostVO(Long postId) {
        Post post = postMapper.findById(postId);
        return post == null || !canView(post, UserContext.getRequired()) ? null : toPostVO(post);
    }

    /** 取消精品标志（仅管理员）。 */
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
        postMediaMapper.deleteVideos(postId);
    }

    /** 取消公告标志（仅管理员）。 */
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
        cleanup.clearAnnouncements(postId);
    }

    private boolean isAdmin(Long userId) {
        User user = userMapper.findById(userId);
        return user != null && user.getIsAdmin() != null && user.getIsAdmin() == 1;
    }

    /** 当前用户是否能查看该动态。 */
    @Override
    public boolean canView(Long postId) {
        Long userId = UserContext.getRequired();
        Post post = postMapper.findById(postId);
        return post != null && canView(post, userId);
    }

    /** 指定用户是否能查看该动态（供 @提及等场景复用）。 */
    @Override
    public boolean canView(Long postId, Long userId) {
        Post post = postMapper.findById(postId);
        return post != null && canView(post, userId);
    }

    private boolean canView(Post post, Long userId) {
        // 可见性四档：0仅自己 1好友 2圈子 3广场；好友 = 直接好友 ∪ 圈子成员
        int v = post.getVisibility();
        if (v == 3) {
            // 广场：所有人可见
            return true;
        }
        if (post.getUserId().equals(userId)) {
            // 作者本人永远可见
            return true;
        }
        if (v == 0) {
            // 仅自己：非作者一律不可见
            return false;
        }
        if (v == 1) {
            // 仅好友：直接好友或同圈成员
            return friendshipMapper.isDirectFriend(userId, post.getUserId()) > 0
                    || circleMemberMapper.hasCommonCircle(userId, post.getUserId()) > 0;
        }
        // 仅圈子：查看者须在帖子关联的某个圈子中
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
        Long viewer = UserContext.getRequired();
        vo.setLiked(likeMapper.exists(post.getId(), viewer) > 0);
        vo.setFavorited(favoriteMapper.exists(post.getId(), viewer) > 0);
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
        List<VideoLink> videos = new ArrayList<>();
        List<PostImageVO> imgs = new ArrayList<>();
        for (PostMedia m : media) {
            if (m.getType() == 1) {
                videos.add(new VideoLink(m.getUrl()));
                continue;
            }
            PostImageVO img = new PostImageVO();
            img.setUrl(ossService.signUrl(m.getUrl()));
            img.setThumbUrl(ossService.signUrl(m.getThumbUrl()));
            img.setKey(m.getUrl());
            imgs.add(img);
        }
        vo.setVideos(videos);
        vo.setImages(imgs);
        return vo;
    }

    private int imageCount(List<PostMedia> media) {
        return (int) media.stream().filter(m -> m.getType() == 0).count();
    }

    private List<PostMedia> prepareMedia(PostRequest req, String content, List<PostMedia> previous, boolean featured,
                                         boolean announcement, Long userId) {
        Map<String, PostMedia> existing = new HashMap<>();
        List<PostMedia> result = new ArrayList<>();
        List<VideoLink> videos = new ArrayList<>();
        for (PostMedia item : previous) {
            if (item.getType() == 0) {
                existing.put(item.getUrl(), item);
                if (req.getImages() == null) result.add(item);
            } else if (req.getVideos() == null) {
                videos.add(new VideoLink(item.getUrl()));
            }
        }
        boolean extended = featured && !announcement;
        int limit = extended ? 30 : MAX_IMAGES;
        if (req.getImages() != null) {
            Set<String> keys = new LinkedHashSet<>();
            for (PostImageRequest image : req.getImages()) {
                String key = image == null ? null : image.getKey();
                if (key == null || !keys.add(key)) throw new BusinessException("图片无效或重复");
                PostMedia item = existing.get(key);
                if (item == null) {
                    if (!key.matches("post/" + userId + "/[a-f0-9]{32}[.](jpg|jpeg|png|webp|gif)")) {
                        throw new BusinessException("请重新上传图片");
                    }
                    item = new PostMedia();
                    item.setType(0);
                    item.setUrl(key);
                    item.setThumbUrl(key);
                }
                result.add(item);
            }
        }
        // 取消精品后原有图片仍可保留，但不能再增加超限图片。
        if (result.size() > limit && (announcement || result.stream().anyMatch(m -> !existing.containsKey(m.getUrl())))) {
            throw new BusinessException("图片最多 " + limit + " 张");
        }
        if (content == null && result.isEmpty()) {
            throw new BusinessException("正文和图片不能同时为空");
        }
        if (req.getVideos() != null) videos.addAll(req.getVideos());
        if (!extended && !videos.isEmpty()) throw new BusinessException("仅非公告的精品动态可添加视频");
        if (videos.size() > 5) throw new BusinessException("视频最多 5 个");
        for (VideoLink video : videos) {
            String url = video == null ? null : video.url();
            if (!validVideo(url)) throw new BusinessException("请输入有效的 B 站或 YouTube HTTPS 链接");
            PostMedia item = new PostMedia();
            item.setType(1);
            item.setUrl(url);
            result.add(item);
        }
        return result;
    }

    private boolean validVideo(String url) {
        if (url == null || url.length() > 500) return false;
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            return "https".equalsIgnoreCase(uri.getScheme()) && host != null && uri.getUserInfo() == null
                    && host.toLowerCase(java.util.Locale.ROOT).matches("([a-z0-9-]+[.])*(bilibili[.]com|youtube[.]com)|youtu[.]be|b23[.]tv");
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private void saveMedia(Long postId, List<PostMedia> media) {
        int order = 0;
        for (PostMedia item : media) {
            item.setPostId(postId);
            item.setSortOrder(order++);
            postMediaMapper.insert(item);
        }
    }

    private Set<String> imageKeys(List<PostMedia> media) {
        Set<String> keys = new LinkedHashSet<>();
        for (PostMedia item : media) {
            if (item.getType() != 0) continue;
            keys.add(item.getUrl());
            if (item.getThumbUrl() != null) keys.add(item.getThumbUrl());
        }
        return keys;
    }

    private void deleteRemovedImages(List<PostMedia> previous, List<PostMedia> retained) {
        Set<String> removed = imageKeys(previous);
        removed.removeAll(imageKeys(retained));
        removed.removeIf(key -> postMediaMapper.referencesKey(key) > 0);
        if (removed.isEmpty()) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                removed.forEach(ossService::deleteObject);
            }
        });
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
