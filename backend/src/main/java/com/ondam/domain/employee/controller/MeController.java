package com.ondam.domain.employee.controller;

import com.ondam.domain.employee.dto.ChangePasswordRequest;
import com.ondam.domain.employee.dto.EmployeeSummaryResponse;
import com.ondam.domain.employee.service.EmployeeService;
import com.ondam.global.security.AuthenticatedEmployee;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 내 정보. 비밀번호를 바꾸기 전에도 늘 열려 있어야 하는 두 API(GET /api/me, PATCH /api/me/password)다. */
@RestController
@RequestMapping("/api/me")
public class MeController {

    private final EmployeeService employeeService;

    public MeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public EmployeeSummaryResponse getMe(@AuthenticationPrincipal AuthenticatedEmployee principal) {
        return employeeService.getMe(principal.id());
    }

    @PatchMapping("/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal AuthenticatedEmployee principal, @Valid @RequestBody ChangePasswordRequest request) {
        employeeService.changePassword(principal.id(), request);
        return ResponseEntity.noContent().build();
    }
}
