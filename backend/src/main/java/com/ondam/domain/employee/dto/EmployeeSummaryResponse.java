package com.ondam.domain.employee.dto;

import com.ondam.domain.employee.entity.Employee;
import com.ondam.domain.employee.entity.EmployeeRole;

/** GET /api/me 응답. 로그인 응답에도 함께 쓴다. */
public record EmployeeSummaryResponse(
        Long id,
        String employeeNo,
        String name,
        EmployeeRole role,
        String position,
        Long deptId,
        String deptName,
        boolean passwordChangeRequired) {

    public static EmployeeSummaryResponse from(Employee employee) {
        var department = employee.getDepartment();
        return new EmployeeSummaryResponse(
                employee.getId(),
                employee.getEmployeeNo(),
                employee.getName(),
                employee.getRole(),
                employee.getPosition(),
                department != null ? department.getId() : null,
                department != null ? department.getName() : null,
                employee.requiresPasswordChange());
    }
}
