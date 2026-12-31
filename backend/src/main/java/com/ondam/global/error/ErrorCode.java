package com.ondam.global.error;

import org.springframework.http.HttpStatus;

/** 개발 문서 9장의 오류 코드. 기능을 만들면서 여기에 추가합니다. */
public enum ErrorCode {

    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값을 확인해 주세요"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 주소를 찾을 수 없어요"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "잠시 후 다시 시도해 주세요"),

    AUTH_INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "사원번호 또는 비밀번호가 올바르지 않아요"),
    AUTH_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "로그인이 만료됐어요. 다시 로그인해 주세요"),
    AUTH_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "로그인이 필요해요"),
    AUTH_ACCOUNT_LOCKED(HttpStatus.UNAUTHORIZED, "잠긴 계정이에요. 인사팀에 문의해 주세요"),
    AUTH_PASSWORD_CHANGE_REQUIRED(HttpStatus.FORBIDDEN, "비밀번호를 먼저 바꿔야 해요"),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "이 작업을 할 수 있는 권한이 없어요"),

    EMPLOYEE_NOT_FOUND(HttpStatus.NOT_FOUND, "직원을 찾을 수 없어요"),
    DEPARTMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "부서를 찾을 수 없어요"),
    EMPLOYEE_NO_EXHAUSTED(HttpStatus.CONFLICT, "그 해에 쓸 수 있는 사원번호를 모두 썼어요"),
    EMAIL_DUPLICATED(HttpStatus.CONFLICT, "이미 쓰고 있는 이메일이에요");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
