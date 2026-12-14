package com.ondam.domain.auth.service;

import com.ondam.domain.auth.dto.LoginRequest;
import com.ondam.domain.auth.entity.RefreshToken;
import com.ondam.domain.auth.repository.RefreshTokenRepository;
import com.ondam.domain.employee.dto.EmployeeSummaryResponse;
import com.ondam.domain.employee.entity.Employee;
import com.ondam.domain.employee.repository.EmployeeRepository;
import com.ondam.global.error.BusinessException;
import com.ondam.global.error.ErrorCode;
import com.ondam.global.security.JwtProvider;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 로그인·토큰 갱신·로그아웃. 그룹웨어 방식이라 회원가입은 없다 — 계정은 인사팀이 미리 만들어 둔다. */
@Service
@Transactional(readOnly = true)
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final EmployeeRepository employeeRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final Duration refreshTokenTtl;

    public AuthService(
            EmployeeRepository employeeRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtProvider jwtProvider,
            @Value("${jwt.refresh-token-days}") long refreshTokenDays) {
        this.employeeRepository = employeeRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.refreshTokenTtl = Duration.ofDays(refreshTokenDays);
    }

    @Transactional
    public LoginResult login(LoginRequest request) {
        Employee employee = employeeRepository.findByEmployeeNo(request.employeeNo())
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_INVALID_CREDENTIALS));

        if (employee.isLoginBlocked()) {
            throw new BusinessException(ErrorCode.AUTH_ACCOUNT_LOCKED);
        }
        if (employee.getPasswordHash() == null || !passwordEncoder.matches(request.password(), employee.getPasswordHash())) {
            throw new BusinessException(ErrorCode.AUTH_INVALID_CREDENTIALS);
        }

        employee.recordLogin();

        String accessToken = jwtProvider.generateAccessToken(employee);
        String rawRefreshToken = issueRefreshToken(employee, request.rememberMe());

        return new LoginResult(accessToken, rawRefreshToken, request.rememberMe(), EmployeeSummaryResponse.from(employee));
    }

    @Transactional
    public RefreshResult refresh(String rawRefreshToken) {
        RefreshToken current = findValidRefreshToken(rawRefreshToken);
        Employee employee = current.getEmployee();

        if (employee.isLoginBlocked()) {
            refreshTokenRepository.delete(current);
            throw new BusinessException(ErrorCode.AUTH_ACCOUNT_LOCKED);
        }

        boolean rememberMe = current.isRememberMe();
        refreshTokenRepository.delete(current);

        String accessToken = jwtProvider.generateAccessToken(employee);
        String newRawRefreshToken = issueRefreshToken(employee, rememberMe);

        return new RefreshResult(accessToken, newRawRefreshToken, rememberMe, employee.requiresPasswordChange());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokenRepository.deleteByTokenHash(hash(rawRefreshToken));
    }

    private RefreshToken findValidRefreshToken(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash(rawRefreshToken))
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_TOKEN_INVALID));

        if (token.isExpired()) {
            refreshTokenRepository.delete(token);
            throw new BusinessException(ErrorCode.AUTH_TOKEN_EXPIRED);
        }
        return token;
    }

    private String issueRefreshToken(Employee employee, boolean rememberMe) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        refreshTokenRepository.save(
                new RefreshToken(employee, hash(rawToken), rememberMe, Instant.now().plus(refreshTokenTtl)));
        return rawToken;
    }

    private String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256을 쓸 수 없어요", e);
        }
    }

    /** 로그인 성공 결과. rawRefreshToken은 JSON으로 내보내지 않고 컨트롤러가 쿠키로만 심는다. */
    public record LoginResult(String accessToken, String rawRefreshToken, boolean rememberMe, EmployeeSummaryResponse employee) {
    }

    /** 토큰 갱신 결과. */
    public record RefreshResult(String accessToken, String rawRefreshToken, boolean rememberMe, boolean passwordChangeRequired) {
    }
}
