package com.ondam.domain.employee.dto;

import com.ondam.domain.employee.entity.EmploymentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * PATCH /api/employees/{id} 요청. 안 보낸(null) 칸은 그대로 둔다.
 * phone, extension, workLocation, jobDuty는 빈 글자를 보내면 지워지고, 직속 상사는 removeManager로 지운다.
 * 역할과 계정 상태는 관리자 API(/api/admin/accounts, 13단계)에서 바꾼다.
 */
public record UpdateEmployeeRequest(
        @Pattern(regexp = NOT_BLANK, message = "이름을 입력해 주세요") @Size(max = 30) String name,
        @Pattern(regexp = NOT_BLANK, message = "이메일을 입력해 주세요") @Email @Size(max = 100) String email,
        Long deptId,
        @Pattern(regexp = NOT_BLANK, message = "직급을 입력해 주세요") @Size(max = 20) String position,
        EmploymentType employmentType,
        LocalDate hireDate,
        Long managerId,
        boolean removeManager,
        @Size(max = 20) String phone,
        @Size(max = 10) String extension,
        @Size(max = 50) String workLocation,
        @Size(max = 100) String jobDuty) {

    private static final String NOT_BLANK = "(?s).*\\S.*";
}
