package com.suiyueji.dto;

import java.time.Instant;

public record LoginResponse(String token, Instant expiresAt, Long userId, String nickname, boolean newUser) {
}