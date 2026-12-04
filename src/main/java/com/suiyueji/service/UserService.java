package com.suiyueji.service;

import com.suiyueji.common.UnauthorizedException;
import com.suiyueji.dto.UserInfo;
import com.suiyueji.entity.User;
import com.suiyueji.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public UserInfo getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new UnauthorizedException();
        }
        return new UserInfo(user.getId(), user.getPhone(), user.getNickname());
    }
}