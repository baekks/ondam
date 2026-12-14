package com.ondam.domain.auth.dto;

/** POST /api/auth/refresh 응답. */
public record RefreshResponse(String accessToken, boolean passwordChangeRequired) {
}
