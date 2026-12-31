package com.ondam.domain.employee.repository;

/** 부서와 인원 수. 퇴사자는 세지 않는다. */
public record DepartmentHeadcount(Long id, String name, long employeeCount) {
}
