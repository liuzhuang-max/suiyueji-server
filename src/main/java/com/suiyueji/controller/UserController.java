package com.suiyueji.controller;

import com.suiyueji.common.Result;
import com.suiyueji.config.AuthInterceptor;
import com.suiyueji.dto.UserInfo;
import com.suiyueji.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public Result<UserInfo> me(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId) {
        return Result.ok(userService.getUserInfo(userId));
    }
}