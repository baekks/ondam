package com.ondam.domain.employee.entity;

/** employee.status. */
public enum EmployeeStatus {
    /** 인사팀이 막 만든 계정. password_changed_at이 NULL이면 첫 로그인 비밀번호 변경이 필요하다. */
    INVITED,
    ACTIVE,
    ON_LEAVE,
    LOCKED,
    RESIGNED,
}
