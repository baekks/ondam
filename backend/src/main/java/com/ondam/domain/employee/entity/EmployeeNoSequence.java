package com.ondam.domain.employee.entity;

import com.ondam.global.error.BusinessException;
import com.ondam.global.error.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 입사 연도별 마지막 사원번호 순번. 연도와 순번만 있는 표라서 BaseTimeEntity를 상속하지 않는다. */
@Entity
@Table(name = "employee_no_sequence")
public class EmployeeNoSequence {

    private static final int MAX_SEQ = 9_999;

    @Id
    private Integer year;

    @Column(name = "last_seq", nullable = false)
    private int lastSeq;

    protected EmployeeNoSequence() {
    }

    /** 순번을 하나 올리고 사원번호를 만든다. 예: 2027년 첫 번째 → E20270001 */
    public String issueNext() {
        if (lastSeq >= MAX_SEQ) {
            throw new BusinessException(ErrorCode.EMPLOYEE_NO_EXHAUSTED);
        }
        lastSeq++;
        return String.format("E%04d%04d", year, lastSeq);
    }
}
