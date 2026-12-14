package com.ondam.global.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ondam.global.error.ErrorCode;
import com.ondam.global.error.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.MediaType;

/** 필터는 DispatcherServlet 이전에 돌기 때문에 GlobalExceptionHandler를 타지 않는다. 같은 { code, message } 형식을 직접 써 준다. */
public final class SecurityErrorWriter {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private SecurityErrorWriter() {
    }

    public static void write(HttpServletResponse response, ErrorCode errorCode) throws IOException {
        write(response, errorCode, errorCode.getMessage());
    }

    public static void write(HttpServletResponse response, ErrorCode errorCode, String message) throws IOException {
        response.setStatus(errorCode.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(MAPPER.writeValueAsString(ErrorResponse.of(errorCode, message)));
    }
}
