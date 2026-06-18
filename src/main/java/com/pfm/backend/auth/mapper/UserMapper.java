package com.pfm.backend.auth.mapper;

import com.pfm.backend.auth.domain.UserAccount;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {
    @Insert("INSERT INTO user_account (email, password_hash, display_name) VALUES (#{email}, #{passwordHash}, #{displayName})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserAccount user);

    @Select("SELECT id, email, password_hash AS passwordHash, display_name AS displayName, created_at AS createdAt FROM user_account WHERE email = #{email}")
    UserAccount findByEmail(String email);

    @Select("SELECT id, email, password_hash AS passwordHash, display_name AS displayName, created_at AS createdAt FROM user_account WHERE id = #{id}")
    UserAccount findById(Long id);
}
