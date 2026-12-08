package com.wumi.mapper;

import com.wumi.entity.Circle;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

/** 圈子 Mapper：圈子的增查删。 */
@Mapper
public interface CircleMapper {

    @Insert("INSERT INTO circles(name, avatar, owner_id, create_time) VALUES(#{name}, #{avatar}, #{ownerId}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Circle circle);

    @Select("SELECT * FROM circles WHERE id = #{id}")
    Circle findById(Long id);

    @Delete("DELETE FROM circles WHERE id = #{id}")
    int delete(Long id);
}
