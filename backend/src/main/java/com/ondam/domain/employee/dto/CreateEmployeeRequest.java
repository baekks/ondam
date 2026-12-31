package com.ondam.domain.employee.dto;

import com.ondam.domain.employee.entity.EmployeeRole;
import com.ondam.domain.employee.entity.EmploymentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** POST /api/employees 요청. managerId부터는 비워도 된다. */
public record CreateEmployeeRequest(
        @NotBlank @Size(max = 20) String employeeNo,
        @NotBlank @Size(max = 30) String name,
        @NotBlank @Email @Size(max = 100) String email,
        @NotNull Long deptId,
        @NotBlank @Size(max = 20) String position,
        @NotNull EmployeeRole role,
        @NotNull EmploymentType employmentType,
        @NotNull LocalDate hireDate,
        @NotBlank @Pattern(regexp = PasswordPolicy.PATTERN, message = PasswordPolicy.MESSAGE) String initialPassword,
        Long managerId,
        @Size(max = 20) String phone,
        @Size(max = 10) String extension,
        @Size(max = 50) String workLocation,
        @Size(max = 100) String jobDuty) {
}
