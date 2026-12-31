package com.ondam.domain.employee.entity;

/** employee.role. JWT의 role 클레임과 @PreAuthorize("hasAuthority(...)")에 그대로 쓰입니다. */
public enum EmployeeRole {
    ADMIN,
    TEAM_LEAD,
    MEMBER,
}
