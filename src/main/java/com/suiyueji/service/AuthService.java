package com.suiyueji.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.suiyueji.common.BusinessException;
import com.suiyueji.common.PhoneUtils;
import com.suiyueji.common.TokenUtils;
import com.suiyueji.config.AuthProperties;
import com.suiyueji.dto.LoginResponse;
import com.suiyueji.entity.LoginToken;
import com.suiyueji.entity.User;
import com.suiyueji.mapper.LoginTokenMapper;
import com.suiyueji.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthProperties authProperties;
    private final UserMapper userMapper;
    private final LoginTokenMapper loginTokenMapper;

    public AuthService(AuthProperties authProperties, UserMapper userMapper, LoginTokenMapper loginTokenMapper) {
        this.authProperties = authProperties;
        this.userMapper = userMapper;
        this.loginTokenMapper = loginTokenMapper;
    }

    @Transactional
    public LoginResponse login(String rawPhone, String rawCode) {
        String phone = rawPhone == null ? null : rawPhone.trim();
        if (!PhoneUtils.isValidMainlandMobile(phone)) {
            throw new BusinessException(1002, "请输入正确的11位手机号");
        }
        checkCode(rawCode);

        boolean newUser = false;
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null) {
            // Rare race: two first logins at the same instant. The unique key protects the data;
            // one request fails and can simply be retried.
            user = new User();
            user.setPhone(phone);
            userMapper.insert(user);
            newUser = true;
        }

        String token = TokenUtils.generateToken();
        // Token times are always UTC, so the computer's time zone never matters.
        LocalDateTime expiresAt = LocalDateTime.now(ZoneOffset.UTC).plusDays(authProperties.getTokenDays());

        LoginToken loginToken = new LoginToken();
        loginToken.setUserId(user.getId());
        loginToken.setTokenHash(TokenUtils.sha256Hex(token));
        loginToken.setExpiresAt(expiresAt);
        loginTokenMapper.insert(loginToken);

        return new LoginResponse(token, expiresAt.toInstant(ZoneOffset.UTC), user.getId(), user.getNickname(), newUser);
    }

    /** Returns the stored token record if the token exists and has not expired, otherwise null. */
    public LoginToken findValidToken(String token) {
        LoginToken loginToken = loginTokenMapper.selectOne(
                new LambdaQueryWrapper<LoginToken>().eq(LoginToken::getTokenHash, TokenUtils.sha256Hex(token)));
        if (loginToken == null) {
            return null;
        }
        if (!loginToken.getExpiresAt().isAfter(LocalDateTime.now(ZoneOffset.UTC))) {
            return null;
        }
        return loginToken;
    }

    public void logout(Long tokenId) {
        loginTokenMapper.deleteById(tokenId);
    }

    private void checkCode(String rawCode) {
        String expected = authProperties.getFixedCode();
        if (expected == null || expected.isBlank()) {
            log.error("app.auth.fixed-code is not configured");
            throw new IllegalStateException("Login code is not configured");
        }
        String code = rawCode == null ? "" : rawCode.trim();
        boolean same = MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), code.getBytes(StandardCharsets.UTF_8));
        if (!same) {
            throw new BusinessException(1003, "验证码不正确");
        }
    }
}