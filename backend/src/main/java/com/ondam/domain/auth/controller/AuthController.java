package com.ondam.domain.auth.controller;

import com.ondam.domain.auth.dto.LoginRequest;
import com.ondam.domain.auth.dto.LoginResponse;
import com.ondam.domain.auth.dto.RefreshResponse;
import com.ondam.domain.auth.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 그룹웨어 방식 로그인: 회원가입 없음, 사원번호 + 비밀번호. Refresh Token은 HttpOnly 쿠키(Path=/api/auth)로만 오간다. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String REFRESH_COOKIE = "refresh_token";
    private static final String REFRESH_COOKIE_PATH = "/api/auth";

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        AuthService.LoginResult result = authService.login(request);
        setRefreshCookie(response, result.rawRefreshToken(), result.rememberMe());
        return new LoginResponse(result.accessToken(), result.employee().passwordChangeRequired(), result.employee());
    }

    @PostMapping("/refresh")
    public RefreshResponse refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken, HttpServletResponse response) {
        AuthService.RefreshResult result = authService.refresh(refreshToken);
        setRefreshCookie(response, result.rawRefreshToken(), result.rememberMe());
        return new RefreshResponse(result.accessToken(), result.passwordChangeRequired());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken, HttpServletResponse response) {
        authService.logout(refreshToken);
        clearRefreshCookie(response);
        return ResponseEntity.noContent().build();
    }

    private void setRefreshCookie(HttpServletResponse response, String rawRefreshToken, boolean rememberMe) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(REFRESH_COOKIE, rawRefreshToken)
                .httpOnly(true)
                .sameSite("Strict")
                .path(REFRESH_COOKIE_PATH);
        if (rememberMe) {
            builder.maxAge(Duration.ofDays(14));
        }
        response.addHeader(HttpHeaders.SET_COOKIE, builder.build().toString());
    }

    private void clearRefreshCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .sameSite("Strict")
                .path(REFRESH_COOKIE_PATH)
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
