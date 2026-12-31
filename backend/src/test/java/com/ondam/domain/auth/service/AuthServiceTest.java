package com.ondam.domain.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.ondam.domain.auth.dto.LoginRequest;
import com.ondam.domain.auth.entity.RefreshToken;
import com.ondam.domain.auth.repository.RefreshTokenRepository;
import com.ondam.domain.employee.entity.Employee;
import com.ondam.domain.employee.entity.EmployeeRole;
import com.ondam.domain.employee.repository.EmployeeRepository;
import com.ondam.global.error.BusinessException;
import com.ondam.global.error.ErrorCode;
import com.ondam.global.security.JwtProvider;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    EmployeeRepository employeeRepository;

    @Mock
    RefreshTokenRepository refreshTokenRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    JwtProvider jwtProvider;

    AuthService authService;
    Employee employee;

    @BeforeEach
    void setUp() {
        authService = new AuthService(employeeRepository, refreshTokenRepository, passwordEncoder, jwtProvider, 14);
        employee = mock(Employee.class);
    }

    @Test
    void 로그인에_성공하면_access_token과_내_정보를_돌려준다() {
        given(employee.getId()).willReturn(1L);
        given(employee.getEmployeeNo()).willReturn("E20210002");
        given(employee.getName()).willReturn("이도현");
        given(employee.getRole()).willReturn(EmployeeRole.TEAM_LEAD);
        given(employee.getPosition()).willReturn("팀장");
        given(employee.getDepartment()).willReturn(null);
        given(employeeRepository.findByEmployeeNo("E20210002")).willReturn(Optional.of(employee));
        given(employee.isLoginBlocked()).willReturn(false);
        given(employee.getPasswordHash()).willReturn("hashed");
        given(passwordEncoder.matches("ondam1234!", "hashed")).willReturn(true);
        given(employee.requiresPasswordChange()).willReturn(false);
        given(jwtProvider.generateAccessToken(employee)).willReturn("access-token");

        AuthService.LoginResult result = authService.login(new LoginRequest("E20210002", "ondam1234!", false));

        assertThat(result.accessToken()).isEqualTo("access-token");
        assertThat(result.employee().passwordChangeRequired()).isFalse();
        verify(employee, times(1)).recordLogin();
        verify(refreshTokenRepository, times(1)).save(any());
    }

    @Test
    void 비밀번호가_틀리면_AUTH_INVALID_CREDENTIALS를_던진다() {
        given(employeeRepository.findByEmployeeNo("E20210002")).willReturn(Optional.of(employee));
        given(employee.isLoginBlocked()).willReturn(false);
        given(employee.getPasswordHash()).willReturn("hashed");
        given(passwordEncoder.matches("wrong", "hashed")).willReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("E20210002", "wrong", false)))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.AUTH_INVALID_CREDENTIALS);
    }

    @Test
    void 없는_사번이면_AUTH_INVALID_CREDENTIALS를_던진다() {
        given(employeeRepository.findByEmployeeNo("E00000000")).willReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("E00000000", "ondam1234!", false)))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.AUTH_INVALID_CREDENTIALS);
    }

    @Test
    void 잠긴_계정이면_AUTH_ACCOUNT_LOCKED를_던진다() {
        given(employeeRepository.findByEmployeeNo("E20210002")).willReturn(Optional.of(employee));
        given(employee.isLoginBlocked()).willReturn(true);

        assertThatThrownBy(() -> authService.login(new LoginRequest("E20210002", "ondam1234!", false)))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.AUTH_ACCOUNT_LOCKED);

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void refresh는_기존_토큰을_지우고_새_토큰으로_교체한다() {
        RefreshToken oldToken = mock(RefreshToken.class);
        given(oldToken.isExpired()).willReturn(false);
        given(oldToken.getEmployee()).willReturn(employee);
        given(oldToken.isRememberMe()).willReturn(true);
        given(employee.isLoginBlocked()).willReturn(false);
        given(employee.requiresPasswordChange()).willReturn(true);
        given(refreshTokenRepository.findByTokenHash(anyString())).willReturn(Optional.of(oldToken));
        given(jwtProvider.generateAccessToken(employee)).willReturn("new-access-token");

        AuthService.RefreshResult result = authService.refresh("raw-refresh-token");

        assertThat(result.accessToken()).isEqualTo("new-access-token");
        assertThat(result.passwordChangeRequired()).isTrue();
        assertThat(result.rememberMe()).isTrue();
        verify(refreshTokenRepository, times(1)).delete(oldToken);
        verify(refreshTokenRepository, times(1)).save(any());
    }

    @Test
    void refresh_토큰이_없으면_AUTH_TOKEN_INVALID를_던진다() {
        given(refreshTokenRepository.findByTokenHash(anyString())).willReturn(Optional.empty());

        assertThatThrownBy(() -> authService.refresh("raw-refresh-token"))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.AUTH_TOKEN_INVALID);
    }

    @Test
    void refresh_토큰이_만료됐으면_AUTH_TOKEN_EXPIRED를_던지고_지운다() {
        RefreshToken expired = mock(RefreshToken.class);
        given(expired.isExpired()).willReturn(true);
        given(refreshTokenRepository.findByTokenHash(anyString())).willReturn(Optional.of(expired));

        assertThatThrownBy(() -> authService.refresh("raw-refresh-token"))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.AUTH_TOKEN_EXPIRED);

        verify(refreshTokenRepository, times(1)).delete(expired);
    }
}
