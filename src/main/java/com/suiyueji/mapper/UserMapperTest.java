package com.suiyueji.mapper;

import com.suiyueji.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    @Test
    void insertAndSelect() {
        User user = new User();
        user.setPhone("13800000000");
        user.setNickname("测试用户");

        int rows = userMapper.insert(user);
        assertEquals(1, rows);
        assertNotNull(user.getId());

        User found = userMapper.selectById(user.getId());
        assertEquals("13800000000", found.getPhone());
        assertEquals("测试用户", found.getNickname());
        assertNotNull(found.getCreatedAt());
    }
}