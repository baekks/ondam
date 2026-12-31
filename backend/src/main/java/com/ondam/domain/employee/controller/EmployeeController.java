package com.ondam.domain.employee.controller;

import com.ondam.domain.employee.dto.CreateEmployeeRequest;
import com.ondam.domain.employee.dto.EmployeeDetailResponse;
import com.ondam.domain.employee.dto.EmployeeListItemResponse;
import com.ondam.domain.employee.dto.EmployeeStatsResponse;
import com.ondam.domain.employee.dto.UpdateEmployeeRequest;
import com.ondam.domain.employee.entity.EmployeeStatus;
import com.ondam.domain.employee.service.PersonnelService;
import com.ondam.global.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 인사관리. 조회는 로그인한 모두, 추가·수정은 ADMIN만. */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final PersonnelService personnelService;

    public EmployeeController(PersonnelService personnelService) {
        this.personnelService = personnelService;
    }

    @GetMapping
    public PageResponse<EmployeeListItemResponse> getEmployees(
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) EmployeeStatus status,
            @PageableDefault(size = 20, sort = "employeeNo") Pageable pageable) {
        return personnelService.search(deptId, keyword, status, pageable);
    }

    @GetMapping("/{id}")
    public EmployeeDetailResponse getEmployee(@PathVariable Long id) {
        return personnelService.getDetail(id);
    }

    @GetMapping("/stats/by-department")
    public EmployeeStatsResponse getStatsByDepartment() {
        return personnelService.getStatsByDepartment();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ADMIN')")
    public EmployeeDetailResponse createEmployee(@Valid @RequestBody CreateEmployeeRequest request) {
        return personnelService.create(request);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public EmployeeDetailResponse updateEmployee(
            @PathVariable Long id, @Valid @RequestBody UpdateEmployeeRequest request) {
        return personnelService.update(id, request);
    }
}
