package com.suiyueji.config;

import com.suiyueji.common.UnauthorizedException;
import com.suiyueji.entity.LoginToken;
import com.suiyueji.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_USER_ID = "authUserId";
    public static final String ATTR_TOKEN_ID = "authTokenId";

    private static final String BEARER = "Bearer ";

    private final AuthService authService;

    public AuthInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Browsers send OPTIONS preflight requests without a token; let them through.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith(BEARER)) {
            throw new UnauthorizedException();
        }

        String token = header.substring(BEARER.length()).trim();
        LoginToken loginToken = authService.findValidToken(token);
        if (loginToken == null) {
            throw new UnauthorizedException();
        }

        request.setAttribute(ATTR_USER_ID, loginToken.getUserId());
        request.setAttribute(ATTR_TOKEN_ID, loginToken.getId());
        return true;
    }
}