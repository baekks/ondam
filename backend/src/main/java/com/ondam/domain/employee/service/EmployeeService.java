package com.ondam.domain.employee.service;

import com.ondam.domain.employee.dto.AdminPasswordResetRequest;
import com.ondam.domain.employee.dto.ChangePasswordRequest;
import com.ondam.domain.employee.dto.EmployeeSummaryResponse;
import com.ondam.domain.employee.entity.Employee;
import com.ondam.domain.employee.repository.EmployeeRepository;
import com.ondam.global.error.BusinessException;
import com.ondam.global.error.ErrorCode;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public EmployeeSummaryResponse getMe(Long employeeId) {
        return EmployeeSummaryResponse.from(getEmployee(employeeId));
    }

    @Transactional
    public void changePassword(Long employeeId, ChangePasswordRequest request) {
        Employee employee = getEmployee(employeeId);

        if (employee.getPasswordHash() == null
                || !passwordEncoder.matches(request.currentPassword(), employee.getPasswordHash())) {
            throw new BusinessException(ErrorCode.AUTH_INVALID_CREDENTIALS, "지금 비밀번호가 올바르지 않아요");
        }
        if (passwordEncoder.matches(request.newPassword(), employee.getPasswordHash())) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "새 비밀번호는 지금 비밀번호와 달라야 해요");
        }

        employee.changePassword(passwordEncoder.encode(request.newPassword()));
    }

    @Transactional
    public void resetPasswordByAdmin(Long employeeId, AdminPasswordResetRequest request) {
        Employee employee = getEmployee(employeeId);
        employee.resetPasswordByAdmin(passwordEncoder.encode(request.newPassword()));
    }

    private Employee getEmployee(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "직원을 찾을 수 없어요"));
    }
}
