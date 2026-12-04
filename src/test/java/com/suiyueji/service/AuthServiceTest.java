package com.suiyueji.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.suiyueji.common.BusinessException;
import com.suiyueji.common.TokenUtils;
import com.suiyueji.config.AuthProperties;
import com.suiyueji.dto.LoginResponse;
import com.suiyueji.entity.LoginToken;
import com.suiyueji.entity.User;
import com.suiyueji.mapper.LoginTokenMapper;
import com.suiyueji.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private AuthProperties authProperties;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private LoginTokenMapper loginTokenMapper;

    @Test
    void loginCreatesUserThenReusesIt() {
        String phone = "13900000001";
        String code = authProperties.getFixedCode();

        LoginResponse first = authService.login(phone, code);
        assertTrue(first.newUser());
        assertNotNull(first.token());

        LoginResponse second = authService.login(phone, code);
        assertFalse(second.newUser());
        assertEquals(first.userId(), second.userId());
        assertNotEquals(first.token(), second.token());

        // The database holds only the hash, never the token itself.
        Long hashed = loginTokenMapper.selectCount(new LambdaQueryWrapper<LoginToken>()
                .eq(LoginToken::getTokenHash, TokenUtils.sha256Hex(first.token())));
        Long raw = loginTokenMapper.selectCount(new LambdaQueryWrapper<LoginToken>()
                .eq(LoginToken::getTokenHash, first.token()));
        assertEquals(1L, hashed);
        assertEquals(0L, raw);
    }

    @Test
    void wrongCodeIsRejectedAndCreatesNoUser() {
        String wrongCode = authProperties.getFixedCode() + "x";

        BusinessException e = assertThrows(BusinessException.class,
                () -> authService.login("13900000002", wrongCode));
        assertEquals(1003, e.getCode());

        Long users = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getPhone, "13900000002"));
        assertEquals(0L, users);
    }

    @Test
    void invalidPhoneIsRejected() {
        BusinessException e = assertThrows(BusinessException.class,
                () -> authService.login("12345", authProperties.getFixedCode()));
        assertEquals(1002, e.getCode());
    }
}