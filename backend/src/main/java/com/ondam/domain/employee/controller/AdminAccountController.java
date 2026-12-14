package com.ondam.domain.employee.controller;

import com.ondam.domain.employee.dto.AdminPasswordResetRequest;
import com.ondam.domain.employee.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 인사팀(ADMIN) 전용. 비밀번호를 잊은 직원의 초기 비밀번호를 다시 정한다. */
@RestController
@RequestMapping("/api/admin/accounts")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminAccountController {

    private final EmployeeService employeeService;

    public AdminAccountController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping("/{id}/password-reset")
    public ResponseEntity<Void> resetPassword(
            @PathVariable Long id, @Valid @RequestBody AdminPasswordResetRequest request) {
        employeeService.resetPasswordByAdmin(id, request);
        return ResponseEntity.noContent().build();
    }
}
