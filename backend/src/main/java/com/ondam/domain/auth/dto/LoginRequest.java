package com.ondam.domain.auth.dto;

import jakarta.validation.constraints.NotBlank;

/** POST /api/auth/login 요청. */
public record LoginRequest(@NotBlank String employeeNo, @NotBlank String password, boolean rememberMe) {
}
