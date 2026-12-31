package com.ondam.global.security;

import com.ondam.global.error.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/** 로그인은 했지만 권한이 모자랄 때(예: ADMIN 아닌 사람이 /api/admin/**) 403을 공통 오류 형식으로 돌려준다. */
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException)
            throws IOException {
        SecurityErrorWriter.write(response, ErrorCode.ACCESS_DENIED);
    }
}
