package com.whokawa.auth.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
