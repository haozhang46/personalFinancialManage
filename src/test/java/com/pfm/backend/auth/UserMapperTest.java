package com.pfm.backend.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.pfm.backend.auth.domain.UserAccount;
import com.pfm.backend.auth.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class UserMapperTest {

    @Autowired UserMapper userMapper;

    @Test
    @Sql(scripts = "/sql/clean-users.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    void insertAndFindByEmail() {
        var user = new UserAccount(null, "test@example.com", "hash", "Test User", null);
        userMapper.insert(user);
        assertThat(user.getId()).isNotNull();
        var found = userMapper.findByEmail("test@example.com");
        assertThat(found.getDisplayName()).isEqualTo("Test User");
    }
}
