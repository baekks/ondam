package com.ondam.domain.auth.dto;

import com.ondam.domain.employee.dto.EmployeeSummaryResponse;

/** POST /api/auth/login 응답. passwordChangeRequired가 true면 화면은 /password-change로만 보낸다. */
public record LoginResponse(String accessToken, boolean passwordChangeRequired, EmployeeSummaryResponse employee) {
}
