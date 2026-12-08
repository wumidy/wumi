package com.wumi.mapper;

import com.wumi.entity.Sticker;
import com.wumi.vo.AdminStickerVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/** 表情包 Mapper：上传、审核、使用计数与审核列表。 */
@Mapper
public interface StickerMapper {

    @Insert("INSERT INTO stickers(url, uploader_id, status, tag, use_count, create_time) " +
            "VALUES(#{url}, #{uploaderId}, #{status}, #{tag}, #{useCount}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Sticker sticker);

    // 全站已通过（按使用次数排序）
    @Select("SELECT * FROM stickers WHERE status = 1 ORDER BY use_count DESC, id DESC")
    List<Sticker> findApproved();

    // 我的表情包（含所有状态）
    @Select("SELECT * FROM stickers WHERE uploader_id = #{userId} ORDER BY id DESC")
    List<Sticker> findByUser(Long userId);

    // 审核列表
    @Select("SELECT * FROM stickers WHERE status = #{status} ORDER BY id DESC")
    List<Sticker> findByStatus(@Param("status") int status);

    @Update("UPDATE stickers SET status = 1 WHERE id = #{id}")
    int approve(Long id);

    @Update("UPDATE stickers SET status = 2 WHERE id = #{id}")
    int reject(Long id);

    @Update("UPDATE stickers SET use_count = use_count + 1 WHERE id = #{id}")
    int incrUseCount(Long id);

    @Select("SELECT * FROM stickers WHERE id = #{id}")
    Sticker findById(Long id);

    // 审核列表（含上传者名；status 为空则查全部）
    @Select("<script>SELECT s.id, s.url, s.uploader_id AS uploaderId, COALESCE(u.display_name, u.username) AS uploaderName, " +
            "s.tag, s.status, s.use_count AS useCount, s.create_time AS createTime " +
            "FROM stickers s LEFT JOIN users u ON s.uploader_id = u.id " +
            "<if test='status != null'>WHERE s.status = #{status}</if> ORDER BY s.id DESC</script>")
    List<AdminStickerVO> findAudits(@Param("status") Integer status);
}
