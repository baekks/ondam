package com.ondam.global.security;

import com.ondam.domain.employee.repository.EmployeeRepository;
import com.ondam.global.error.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 비밀번호를 바꾸기 전(password_changed_at이 NULL)에는 GET /api/me, PATCH /api/me/password,
 * /api/auth/refresh, /api/auth/logout 말고 모든 API를 403 AUTH_PASSWORD_CHANGE_REQUIRED로 막는다.
 * JWT 클레임이 아니라 DB를 다시 읽어서 확인한다 — 인사팀이 비밀번호를 리셋해도 바로 반영되어야 하기 때문이다.
 */
public class PasswordChangeRequiredFilter extends OncePerRequestFilter {

    private static final Set<String> EXEMPT = Set.of(
            "GET /api/me",
            "PATCH /api/me/password",
            "POST /api/auth/refresh",
            "POST /api/auth/logout");

    private final EmployeeRepository employeeRepository;

    public PasswordChangeRequiredFilter(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain chain)
            throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uri = request.getRequestURI();

        boolean isExempt = uri.startsWith("/api/health") || uri.startsWith("/api/auth/")
                || EXEMPT.contains(request.getMethod() + " " + uri);

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof AuthenticatedEmployee principal)
                || isExempt) {
            chain.doFilter(request, response);
            return;
        }

        if (employeeRepository.existsByIdAndPasswordChangedAtIsNull(principal.id())) {
            SecurityErrorWriter.write(response, ErrorCode.AUTH_PASSWORD_CHANGE_REQUIRED);
            return;
        }

        chain.doFilter(request, response);
    }
}
