package com.ondam.domain.employee.dto;

import com.ondam.domain.employee.entity.Employee;
import com.ondam.domain.employee.entity.EmployeeStatus;
import java.time.LocalDate;

/** GET /api/employees 목록 한 줄. */
public record EmployeeListItemResponse(
        Long id,
        String employeeNo,
        String name,
        String email,
        Long deptId,
        String deptName,
        String position,
        LocalDate hireDate,
        String phone,
        EmployeeStatus status) {

    public static EmployeeListItemResponse from(Employee employee) {
        var department = employee.getDepartment();
        return new EmployeeListItemResponse(
                employee.getId(),
                employee.getEmployeeNo(),
                employee.getName(),
                employee.getEmail(),
                department != null ? department.getId() : null,
                department != null ? department.getName() : null,
                employee.getPosition(),
                employee.getHireDate(),
                employee.getPhone(),
                employee.getStatus());
    }
}
