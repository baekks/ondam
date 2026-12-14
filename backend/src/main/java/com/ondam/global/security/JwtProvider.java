package com.ondam.global.security;

import com.ondam.domain.employee.entity.Employee;
import com.ondam.domain.employee.entity.EmployeeRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 인증(JWT) 설계: Access Token 30분, sub(직원 ID)·role·deptId를 담는다. 비밀키는 JWT_SECRET 환경 변수. */
@Component
public class JwtProvider {

    private final SecretKey key;
    private final Duration accessTokenTtl;

    public JwtProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-minutes}") long accessTokenMinutes) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenTtl = Duration.ofMinutes(accessTokenMinutes);
    }

    public String generateAccessToken(Employee employee) {
        Instant now = Instant.now();
        var builder = Jwts.builder()
                .subject(String.valueOf(employee.getId()))
                .claim("employeeNo", employee.getEmployeeNo())
                .claim("role", employee.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessTokenTtl)));

        if (employee.getDepartment() != null) {
            builder.claim("deptId", String.valueOf(employee.getDepartment().getId()));
        }
        return builder.signWith(key).compact();
    }

    /** 토큰을 검사해 인증 주체를 돌려준다. 만료·위변조면 그대로 예외를 던지니 호출하는 쪽(JwtAuthenticationFilter)에서 잡는다. */
    public AuthenticatedEmployee parse(String token) throws JwtException {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();

        Long employeeId = Long.valueOf(claims.getSubject());
        EmployeeRole role = EmployeeRole.valueOf(claims.get("role", String.class));
        String deptIdClaim = claims.get("deptId", String.class);
        Long deptId = deptIdClaim != null ? Long.valueOf(deptIdClaim) : null;

        return new AuthenticatedEmployee(employeeId, claims.get("employeeNo", String.class), role, deptId);
    }
}
