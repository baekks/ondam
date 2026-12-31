package com.ondam.domain.employee.dto;

import com.ondam.domain.employee.repository.DepartmentHeadcount;

/** GET /api/departments 응답 한 줄. */
public record DepartmentResponse(Long id, String name, long employeeCount) {

    public static DepartmentResponse from(DepartmentHeadcount headcount) {
        return new DepartmentResponse(headcount.id(), headcount.name(), headcount.employeeCount());
    }
}
