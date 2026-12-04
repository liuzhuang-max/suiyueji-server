package com.suiyueji.controller;

import com.suiyueji.common.BusinessException;
import com.suiyueji.common.PhoneUtils;
import com.suiyueji.common.Result;
import com.suiyueji.dto.SendCodeRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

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
}