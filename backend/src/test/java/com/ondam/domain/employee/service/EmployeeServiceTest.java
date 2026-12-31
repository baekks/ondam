package com.ondam.domain.employee.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.ondam.domain.employee.dto.AdminPasswordResetRequest;
import com.ondam.domain.employee.dto.ChangePasswordRequest;
import com.ondam.domain.employee.entity.Employee;
import com.ondam.domain.employee.repository.EmployeeRepository;
import com.ondam.global.error.BusinessException;
import com.ondam.global.error.ErrorCode;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    EmployeeRepository employeeRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    EmployeeService employeeService;
    Employee employee;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService(employeeRepository, passwordEncoder);
        employee = mock(Employee.class);
        lenient().when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
    }

    @Test
    void 지금_비밀번호가_맞고_새_비밀번호가_다르면_바꾼다() {
        given(employee.getPasswordHash()).willReturn("old-hash");
        given(passwordEncoder.matches("ondam1234!", "old-hash")).willReturn(true);
        given(passwordEncoder.matches("New1234!", "old-hash")).willReturn(false);
        given(passwordEncoder.encode("New1234!")).willReturn("new-hash");

        employeeService.changePassword(1L, new ChangePasswordRequest("ondam1234!", "New1234!"));

        verify(employee, times(1)).changePassword("new-hash");
    }

    @Test
    void 지금_비밀번호가_틀리면_AUTH_INVALID_CREDENTIALS() {
        given(employee.getPasswordHash()).willReturn("old-hash");
        given(passwordEncoder.matches("wrong", "old-hash")).willReturn(false);

        assertThatThrownBy(() -> employeeService.changePassword(1L, new ChangePasswordRequest("wrong", "New1234!")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.AUTH_INVALID_CREDENTIALS);

        verify(employee, never()).changePassword(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void 새_비밀번호가_지금_비밀번호와_같으면_INVALID_INPUT() {
        given(employee.getPasswordHash()).willReturn("old-hash");
        given(passwordEncoder.matches("ondam1234!", "old-hash")).willReturn(true);
        given(passwordEncoder.matches("New1234!", "old-hash")).willReturn(true);

        assertThatThrownBy(() -> employeeService.changePassword(1L, new ChangePasswordRequest("ondam1234!", "New1234!")))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_INPUT);
    }

    @Test
    void 인사팀_비밀번호_초기화는_password_changed_at을_되돌린다() {
        given(passwordEncoder.encode("Reset1234!")).willReturn("reset-hash");

        employeeService.resetPasswordByAdmin(1L, new AdminPasswordResetRequest("Reset1234!"));

        verify(employee, times(1)).resetPasswordByAdmin("reset-hash");
    }

    @Test
    void 없는_직원이면_EMPLOYEE_NOT_FOUND() {
        given(employeeRepository.findById(2L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getMe(2L))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.EMPLOYEE_NOT_FOUND);
    }

    @Test
    void getMe는_요약_정보를_돌려준다() {
        given(employee.getId()).willReturn(1L);
        given(employee.getEmployeeNo()).willReturn("E20240007");
        given(employee.getName()).willReturn("김서연");
        given(employee.getRole()).willReturn(com.ondam.domain.employee.entity.EmployeeRole.MEMBER);
        given(employee.getPosition()).willReturn("사원");
        given(employee.getDepartment()).willReturn(null);
        given(employee.requiresPasswordChange()).willReturn(true);

        var summary = employeeService.getMe(1L);

        assertThat(summary.employeeNo()).isEqualTo("E20240007");
        assertThat(summary.passwordChangeRequired()).isTrue();
    }
}
