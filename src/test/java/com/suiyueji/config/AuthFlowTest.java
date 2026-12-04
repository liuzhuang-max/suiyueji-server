package com.suiyueji.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.suiyueji.common.TokenUtils;
import com.suiyueji.dto.LoginResponse;
import com.suiyueji.entity.LoginToken;
import com.suiyueji.mapper.LoginTokenMapper;
import com.suiyueji.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthFlowTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AuthService authService;
    @Autowired
    private AuthProperties authProperties;
    @Autowired
    private LoginTokenMapper loginTokenMapper;

    @Test
    void protectedPathNeedsValidToken() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));

        mockMvc.perform(get("/api/me").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void healthStaysPublic() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    @Test
    void loginMeLogoutFlow() throws Exception {
        LoginResponse login = authService.login("13900000003", authProperties.getFixedCode());
        String bearer = "Bearer " + login.token();

        mockMvc.perform(get("/api/me").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.phone").value("13900000003"));

        mockMvc.perform(post("/api/auth/logout").header("Authorization", bearer))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/me").header("Authorization", bearer))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        LoginResponse login = authService.login("13900000004", authProperties.getFixedCode());

        LoginToken stored = loginTokenMapper.selectOne(new LambdaQueryWrapper<LoginToken>()
                .eq(LoginToken::getTokenHash, TokenUtils.sha256Hex(login.token())));
        stored.setExpiresAt(LocalDateTime.now(ZoneOffset.UTC).minusHours(1));
        loginTokenMapper.updateById(stored);

        mockMvc.perform(get("/api/me").header("Authorization", "Bearer " + login.token()))
                .andExpect(status().isUnauthorized());
    }
}