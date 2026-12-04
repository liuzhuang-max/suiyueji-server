package com.suiyueji.common;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException() {
        super("请先登录");
    }
}