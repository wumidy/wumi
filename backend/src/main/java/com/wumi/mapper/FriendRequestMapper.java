package com.wumi.mapper;

import com.wumi.entity.FriendRequest;
import com.wumi.vo.ApplyVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface FriendRequestMapper {

    @Insert("INSERT INTO friend_requests(from_user, to_user, status, create_time) VALUES(#{fromUser}, #{toUser}, 0, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FriendRequest req);

    @Select("SELECT * FROM friend_requests WHERE id = #{id}")
    FriendRequest findById(Long id);

    @Select("SELECT COUNT(*) FROM friend_requests WHERE from_user = #{fromUser} AND to_user = #{toUser} AND status IN (0, 3)")
    int existsPending(@Param("fromUser") Long fromUser, @Param("toUser") Long toUser);

    @Select("SELECT r.id, r.from_user, r.status, r.create_time, u.username, u.avatar " +
            "FROM friend_requests r JOIN users u ON r.from_user = u.id " +
            "WHERE r.to_user = #{userId} AND r.status IN (0, 3) ORDER BY r.create_time DESC")
    List<ApplyVO> findApplies(Long userId);

    @Update("UPDATE friend_requests SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") int status);
}
