package com.hrm.erp.common.dto;

import java.util.List;

public record AuthResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    long expiresIn,
    List<String> roles
) {
    public static AuthResponse of(String accessToken, String refreshToken, long expiresIn, List<String> roles) {
        return new AuthResponse(accessToken, refreshToken, "Bearer", expiresIn, roles);
    }
}