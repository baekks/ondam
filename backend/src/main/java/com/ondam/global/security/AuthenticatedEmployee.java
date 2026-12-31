package com.ondam.global.security;

import com.ondam.domain.employee.entity.EmployeeRole;

/** JWT를 검사한 뒤 SecurityContext에 올려 두는 인증 주체. 컨트롤러에서 @AuthenticationPrincipal로 받는다. */
public record AuthenticatedEmployee(Long id, String employeeNo, EmployeeRole role, Long deptId) {
}
