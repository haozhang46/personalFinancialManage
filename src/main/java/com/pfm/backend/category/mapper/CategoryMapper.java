package com.pfm.backend.category.mapper;

import com.pfm.backend.category.domain.Category;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CategoryMapper {

    @Insert("INSERT INTO category (user_id, name, type, icon, sort_order) VALUES (#{userId}, #{name}, #{type}, #{icon}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);

    @Select("SELECT * FROM category WHERE user_id = #{userId} ORDER BY type, sort_order")
    List<Category> findByUserId(Long userId);

    @Select("SELECT * FROM category WHERE id = #{id} AND user_id = #{userId}")
    Category findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE category SET name = #{name}, icon = #{icon}, sort_order = #{sortOrder} WHERE id = #{id} AND user_id = #{userId}")
    int update(Category category);

    @Delete("DELETE FROM category WHERE id = #{id} AND user_id = #{userId}")
    int delete(@Param("id") Long id, @Param("userId") Long userId);
}
