package com.ondam.global.security;

import com.ondam.global.error.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/** 토큰 없이(또는 인증 안 된 채로) 보호된 주소에 접근하면 401을 공통 오류 형식으로 돌려준다. */
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException {
        SecurityErrorWriter.write(response, ErrorCode.AUTH_TOKEN_INVALID);
    }
}
