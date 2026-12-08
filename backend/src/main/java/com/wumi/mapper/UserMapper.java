package com.wumi.mapper;

import com.wumi.entity.User;
import com.wumi.vo.AdminUserVO;
import com.wumi.vo.FriendVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/** 用户 Mapper：用户 CRUD、登录失败计数与锁定、搜索、后台查询。 */
@Mapper
public interface UserMapper {

    @Insert("INSERT INTO users(username, display_name, password, email, avatar, bio, status, is_admin, login_fail_count, create_time, update_time) " +
            "VALUES(#{username}, #{displayName}, #{password}, #{email}, #{avatar}, #{bio}, #{status}, #{isAdmin}, #{loginFailCount}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT * FROM users WHERE email = #{email}")
    User findByEmail(String email);

    @Select("SELECT * FROM users WHERE id = #{id}")
    User findById(Long id);

    // 登录失败计数 +1
    @Update("UPDATE users SET login_fail_count = login_fail_count + 1 WHERE id = #{id}")
    int incrFailCount(Long id);

    // 登录失败达阈值：计数 +1 并锁定到指定时间
    @Update("UPDATE users SET login_fail_count = login_fail_count + 1, lock_until = #{lockUntil} WHERE id = #{id}")
    int incrFailCountAndLock(@Param("id") Long id, @Param("lockUntil") LocalDateTime lockUntil);

    // 登录成功后清零失败计数与锁定
    @Update("UPDATE users SET login_fail_count = 0, lock_until = null WHERE id = #{id}")
    int resetFailCount(Long id);

    // 更新资料：avatar/bio 为 null 时不覆盖（动态 <script> SQL）
    @Update("<script>UPDATE users SET display_name = #{displayName}, "
            + "<if test='avatar != null'>avatar = #{avatar}, </if>"
            + "<if test='bio != null'>bio = #{bio}, </if>"
            + "update_time = NOW() WHERE id = #{id}</script>")
    int updateProfile(@Param("id") Long id, @Param("displayName") String displayName, @Param("avatar") String avatar, @Param("bio") String bio);

    // 按用户名模糊搜索（排除自己），用于加好友
    @Select("SELECT id, username, avatar FROM users WHERE username LIKE CONCAT('%', #{keyword}, '%') AND id != #{userId} LIMIT 20")
    List<FriendVO> search(@Param("userId") Long userId, @Param("keyword") String keyword);

    // 后台：按状态查询用户（0待审核等）
    @Select("SELECT id, username, email, status, create_time FROM users WHERE status = #{status} ORDER BY create_time DESC")
    List<AdminUserVO> findByStatus(@Param("status") int status);

    // 后台：全部用户列表
    @Select("SELECT id, username, email, status, create_time FROM users ORDER BY id DESC")
    List<AdminUserVO> findAllUsers();

    @Update("UPDATE users SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") int status);

    @Update("UPDATE users SET password = #{password}, update_time = NOW() WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);
}
