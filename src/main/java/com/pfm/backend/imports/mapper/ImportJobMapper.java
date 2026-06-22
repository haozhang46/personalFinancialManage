package com.pfm.backend.imports.mapper;

import com.pfm.backend.imports.domain.ImportJob;
import org.apache.ibatis.annotations.*;

@Mapper
public interface ImportJobMapper {

    @Insert("""
            INSERT INTO import_job (user_id, source_type, original_filename, status, total_rows,
                imported_rows, failed_rows, error_message)
            VALUES (#{userId}, #{sourceType}, #{originalFilename}, #{status}, #{totalRows},
                #{importedRows}, #{failedRows}, #{errorMessage})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ImportJob job);

    @Results(id = "importJobResult", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "sourceType", column = "source_type"),
            @Result(property = "originalFilename", column = "original_filename"),
            @Result(property = "status", column = "status"),
            @Result(property = "totalRows", column = "total_rows"),
            @Result(property = "importedRows", column = "imported_rows"),
            @Result(property = "failedRows", column = "failed_rows"),
            @Result(property = "errorMessage", column = "error_message"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "completedAt", column = "completed_at")
    })
    @Select("SELECT * FROM import_job WHERE id = #{id} AND user_id = #{userId}")
    ImportJob findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
