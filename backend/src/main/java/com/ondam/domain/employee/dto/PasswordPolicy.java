package com.ondam.domain.employee.dto;

/** 새 비밀번호 규칙: 8자 이상, 영문·숫자·특수문자 모두 포함. */
public final class PasswordPolicy {

    public static final String PATTERN = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$";
    public static final String MESSAGE = "비밀번호는 8자 이상이면서 영문·숫자·특수문자를 모두 포함해야 해요";

    private PasswordPolicy() {
    }
}
