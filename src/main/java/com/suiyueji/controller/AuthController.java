package com.suiyueji.controller;

import com.suiyueji.common.BusinessException;
import com.suiyueji.common.PhoneUtils;
import com.suiyueji.common.Result;
import com.suiyueji.config.AuthInterceptor;
import com.suiyueji.dto.LoginRequest;
import com.suiyueji.dto.LoginResponse;
import com.suiyueji.dto.SendCodeRequest;
import com.suiyueji.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/send-code")
    public Result<Void> sendCode(@RequestBody SendCodeRequest request) {
        String phone = request.phone() == null ? null : request.phone().trim();
        if (!PhoneUtils.isValidMainlandMobile(phone)) {
            throw new BusinessException(1002, "请输入正确的11位手机号");
        }
        // MVP: no SMS is sent because the verification code is fixed.
        // Replace this with a real SMS service (plus rate limiting) before launch.
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        return Result.ok(authService.login(request.phone(), request.code()));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestAttribute(AuthInterceptor.ATTR_TOKEN_ID) Long tokenId) {
        authService.logout(tokenId);
        return Result.ok();
    }
}