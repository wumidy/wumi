package com.wumi.mapper;

import com.wumi.dto.AdminContentQuery;

import com.wumi.entity.Post;
import com.wumi.vo.AdminPostVO;
import com.wumi.vo.CheckinDayVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** 动态 Mapper：动态 CRUD 与各视图的可见性/游标分页查询。 */
@Mapper
public interface PostMapper {

    @Insert("INSERT INTO posts(user_id, type, content, visibility, is_featured, is_announcement, streak_days, theme, checkin_date, checkin_status, image_count, like_count, comment_count, is_edited, create_time, update_time) " +
            "VALUES(#{userId}, #{type}, #{content}, #{visibility}, #{isFeatured}, #{isAnnouncement}, #{streakDays}, #{theme}, #{checkinDate}, #{checkinStatus}, #{imageCount}, #{likeCount}, #{commentCount}, #{isEdited}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Post post);

    // 昨天同主题打卡的最后一条 streak_days（连续天数计算用）
    @Select("SELECT streak_days FROM posts WHERE user_id = #{userId} AND type = 1 AND theme = #{theme} AND checkin_date = #{checkinDate} ORDER BY id DESC LIMIT 1")
    Integer findYesterdayStreak(@Param("userId") Long userId, @Param("theme") String theme, @Param("checkinDate") LocalDate checkinDate);

    // 今天同主题是否已打卡（防刷预检）
    @Select("SELECT COUNT(*) FROM posts WHERE user_id = #{userId} AND type = 1 AND theme = #{theme} AND checkin_date = #{checkinDate}")
    int countTodayCheckin(@Param("userId") Long userId, @Param("theme") String theme, @Param("checkinDate") LocalDate checkinDate);

    // 打卡日历：某月每天的打卡日期与当天最大连续天数
    @Select("SELECT checkin_date AS date, MAX(streak_days) AS streak FROM posts WHERE user_id = #{userId} AND type = 1 AND checkin_date BETWEEN #{start} AND #{end} GROUP BY checkin_date ORDER BY checkin_date")
    List<CheckinDayVO> findCheckinCalendar(@Param("userId") Long userId, @Param("start") LocalDate start, @Param("end") LocalDate end);

    // 打卡提醒：昨天打过卡、今天还没打的用户
    @Select("SELECT DISTINCT user_id FROM posts WHERE type = 1 AND checkin_date = #{yesterday} AND user_id NOT IN (SELECT user_id FROM posts WHERE type = 1 AND checkin_date = #{today})")
    List<Long> findUsersNeedReminder(@Param("yesterday") LocalDate yesterday, @Param("today") LocalDate today);

    @Select("SELECT * FROM posts WHERE id = #{id}")
    Post findById(Long id);

    @Select("SELECT * FROM posts WHERE id=#{id} FOR UPDATE")
    Post lockById(Long id);

    // 广场视图：全部可见性=3 的动态（首屏无游标）
    @Select("SELECT * FROM posts WHERE visibility = 3 AND is_announcement = 0 ORDER BY create_time DESC, id DESC LIMIT #{limit}")
    List<Post> findSquare(@Param("limit") int limit);

    // 广场视图游标分页：按(创建时间,id)复合游标取更早数据，避免 offset 深分页
    @Select("SELECT * FROM posts WHERE visibility = 3 AND is_announcement = 0 AND (create_time < #{cursorTime} OR (create_time = #{cursorTime} AND id < #{cursorId})) ORDER BY create_time DESC, id DESC LIMIT #{limit}")
    List<Post> findSquareBefore(@Param("cursorTime") LocalDateTime cursorTime, @Param("cursorId") Long cursorId, @Param("limit") int limit);

    // 好友视图：仅好友档，作者 = 我 或 我的好友（直接好友 ∪ 圈子成员）
    @Select("<script>"
            + "SELECT p.* FROM posts p WHERE p.visibility = 1 AND (p.user_id = #{userId} OR p.user_id IN ("
            + "SELECT CASE WHEN f.user_id = #{userId} THEN f.friend_id ELSE f.user_id END FROM friendships f WHERE f.user_id = #{userId} OR f.friend_id = #{userId} "
            + "UNION "
            + "SELECT cm2.user_id FROM circle_members cm1 JOIN circle_members cm2 ON cm1.circle_id = cm2.circle_id WHERE cm1.user_id = #{userId} AND cm2.user_id != #{userId}))"
            + "<if test='cursorTime != null'> AND (p.create_time &lt; #{cursorTime} OR (p.create_time = #{cursorTime} AND p.id &lt; #{cursorId}))</if>"
            + " ORDER BY p.create_time DESC, p.id DESC LIMIT #{limit}"
            + "</script>")
    List<Post> findFriends(@Param("userId") Long userId, @Param("cursorTime") LocalDateTime cursorTime, @Param("cursorId") Long cursorId, @Param("limit") int limit);

    // 圈子视图：该圈子的仅圈子动态
    @Select("<script>"
            + "SELECT p.* FROM posts p WHERE p.visibility = 2 AND p.id IN (SELECT post_id FROM post_circles WHERE circle_id = #{circleId})"
            + "<if test='cursorTime != null'> AND (p.create_time &lt; #{cursorTime} OR (p.create_time = #{cursorTime} AND p.id &lt; #{cursorId}))</if>"
            + " ORDER BY p.create_time DESC, p.id DESC LIMIT #{limit}"
            + "</script>")
    List<Post> findCircle(@Param("circleId") Long circleId, @Param("cursorTime") LocalDateTime cursorTime, @Param("cursorId") Long cursorId, @Param("limit") int limit);

    // 个人主页视图：某用户自己的全部动态（含仅自己）
    @Select("<script>"
            + "SELECT * FROM posts WHERE user_id = #{userId}"
            + "<if test='cursorTime != null'> AND (create_time &lt; #{cursorTime} OR (create_time = #{cursorTime} AND id &lt; #{cursorId}))</if>"
            + " ORDER BY create_time DESC, id DESC LIMIT #{limit}"
            + "</script>")
    List<Post> findUserPosts(@Param("userId") Long userId, @Param("cursorTime") LocalDateTime cursorTime, @Param("cursorId") Long cursorId, @Param("limit") int limit);

    // 我的打卡记录（type=1）
    @Select("<script>"
            + "SELECT * FROM posts WHERE user_id = #{userId} AND type = 1"
            + "<if test='cursorTime != null'> AND (create_time &lt; #{cursorTime} OR (create_time = #{cursorTime} AND id &lt; #{cursorId}))</if>"
            + " ORDER BY create_time DESC, id DESC LIMIT #{limit}"
            + "</script>")
    List<Post> findCheckins(@Param("userId") Long userId, @Param("cursorTime") LocalDateTime cursorTime, @Param("cursorId") Long cursorId, @Param("limit") int limit);

    // 某用户指定日期之后的打卡记录（AI 打卡总结用）
    @Select("SELECT theme, checkin_date, streak_days FROM posts WHERE user_id = #{userId} AND type = 1 AND checkin_date >= #{start} ORDER BY checkin_date ASC")
    List<Post> findCheckinsSince(@Param("userId") Long userId, @Param("start") LocalDate start);

    // 某用户最近的动态（AI 总结帖子用）
    @Select("SELECT * FROM posts WHERE user_id = #{userId} ORDER BY create_time DESC, id DESC LIMIT #{limit}")
    List<Post> findRecentPosts(@Param("userId") Long userId, @Param("limit") int limit);

    // 仅自己视图：自己的「仅自己」动态
    @Select("<script>"
            + "SELECT * FROM posts WHERE user_id = #{userId} AND visibility = 0"
            + "<if test='cursorTime != null'> AND (create_time &lt; #{cursorTime} OR (create_time = #{cursorTime} AND id &lt; #{cursorId}))</if>"
            + " ORDER BY create_time DESC, id DESC LIMIT #{limit}"
            + "</script>")
    List<Post> findSelf(@Param("userId") Long userId, @Param("cursorTime") LocalDateTime cursorTime, @Param("cursorId") Long cursorId, @Param("limit") int limit);

    // 他人主页：target 的动态中，当前用户可见的（广场 / 仅好友且互为好友 / 仅圈子且同在该圈子）
    @Select("<script>"
            + "SELECT p.* FROM posts p WHERE p.user_id = #{targetUserId} AND ("
            + "p.visibility = 3 "
            + "OR (p.visibility = 1 AND ("
            + "EXISTS (SELECT 1 FROM friendships f WHERE (f.user_id = #{me} AND f.friend_id = #{targetUserId}) OR (f.user_id = #{targetUserId} AND f.friend_id = #{me})) "
            + "OR EXISTS (SELECT 1 FROM circle_members cm1 JOIN circle_members cm2 ON cm1.circle_id = cm2.circle_id WHERE cm1.user_id = #{me} AND cm2.user_id = #{targetUserId})"
            + ")) "
            + "OR (p.visibility = 2 AND EXISTS (SELECT 1 FROM post_circles pc JOIN circle_members cm ON pc.circle_id = cm.circle_id WHERE pc.post_id = p.id AND cm.user_id = #{me}))"
            + ")"
            + "<if test='cursorTime != null'> AND (p.create_time &lt; #{cursorTime} OR (p.create_time = #{cursorTime} AND p.id &lt; #{cursorId}))</if>"
            + " ORDER BY p.create_time DESC, p.id DESC LIMIT #{limit}"
            + "</script>")
    List<Post> findHomePosts(@Param("targetUserId") Long targetUserId, @Param("me") Long me, @Param("cursorTime") LocalDateTime cursorTime, @Param("cursorId") Long cursorId, @Param("limit") int limit);

    @Update("UPDATE posts SET content = #{content}, visibility = #{visibility}, image_count = #{imageCount}, is_featured = #{isFeatured}, is_announcement = #{isAnnouncement}, is_edited = 1, update_time = NOW() WHERE id = #{id}")
    int update(@Param("id") Long id, @Param("content") String content, @Param("visibility") Integer visibility, @Param("imageCount") Integer imageCount, @Param("isFeatured") Integer isFeatured, @Param("isAnnouncement") Integer isAnnouncement);

    // 广场置顶：最新 1 条公告
    @Select("SELECT * FROM posts WHERE is_announcement = 1 AND visibility = 3 ORDER BY create_time DESC, id DESC LIMIT 1")
    Post findLatestAnnouncement();

    // 精品视图：所有精品帖子
    @Select("<script>"
            + "SELECT * FROM posts WHERE is_featured = 1 AND visibility = 3"
            + "<if test='cursorTime != null'> AND (create_time &lt; #{cursorTime} OR (create_time = #{cursorTime} AND id &lt; #{cursorId}))</if>"
            + " ORDER BY create_time DESC, id DESC LIMIT #{limit}"
            + "</script>")
    List<Post> findFeatured(@Param("cursorTime") LocalDateTime cursorTime, @Param("cursorId") Long cursorId, @Param("limit") int limit);

    @Update("UPDATE posts SET is_featured = 0, update_time = NOW() WHERE id = #{id}")
    int clearFeatured(Long id);

    @Update("UPDATE posts SET is_announcement = 0, update_time = NOW() WHERE id = #{id}")
    int clearAnnouncement(Long id);

    @Delete("DELETE FROM posts WHERE id = #{id}")
    int delete(Long id);

    @Update("UPDATE posts SET like_count = like_count + #{delta} WHERE id = #{id}")
    int incrLikeCount(@Param("id") Long id, @Param("delta") int delta);

    @Update("UPDATE posts SET comment_count = comment_count + #{delta} WHERE id = #{id}")
    int incrCommentCount(@Param("id") Long id, @Param("delta") int delta);

    // 先合并动态和回应，再做排序和分页。固定分支避免拼接前端传入的 SQL。
    @Select("""
        <script>
        SELECT x.id,x.post_id,x.type,x.content,x.create_time,COALESCE(u.display_name,u.username,'哈基弥') AS author
        FROM (
          SELECT id,id AS post_id,'post' AS type,user_id,content,create_time,like_count+comment_count AS heat
          FROM posts
          <choose>
            <when test="type == 'featured'"> WHERE is_featured=1 </when>
            <when test="type == 'comment'"> WHERE 1=0 </when>
          </choose>
          <if test="type == 'all' or type == 'comment'">
            UNION ALL
            SELECT c.id,c.post_id,'comment',c.user_id,c.content,c.create_time,p.like_count+p.comment_count
            FROM comments c JOIN posts p ON p.id=c.post_id
          </if>
        ) x LEFT JOIN users u ON u.id=x.user_id
        <where>
          <if test="keyword != null and keyword != ''">
            AND (LOCATE(#{keyword},u.username)>0 OR LOCATE(#{keyword},u.display_name)>0)
          </if>
          <if test="startTime != null"> AND x.create_time &gt;= #{startTime} </if>
          <if test="endTime != null"> AND x.create_time &lt; #{endTime} </if>
        </where>
        ORDER BY
        <choose>
          <when test="sort == 'oldest'"> x.create_time ASC,x.id ASC </when>
          <when test="sort == 'hot'"> x.heat DESC,x.create_time DESC,x.id DESC </when>
          <otherwise> x.create_time DESC,x.id DESC </otherwise>
        </choose>,x.type
        </script>
        """)
    List<AdminPostVO> findAllPosts(AdminContentQuery query);
}
