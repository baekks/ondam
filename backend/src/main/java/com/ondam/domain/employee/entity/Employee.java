package com.ondam.domain.employee.entity;

import com.ondam.global.common.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

/**
 * 그룹웨어 방식 계정. 회원가입이 없고 인사팀(ADMIN)이 사원번호와 초기 비밀번호로 만든다.
 * password_changed_at이 NULL이면 첫 로그인 비밀번호 변경이 필요한 계정이다.
 */
@Entity
@Table(name = "employee")
public class Employee extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_no", nullable = false, length = 20)
    private String employeeNo;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 30)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dept_id")
    private Department department;

    @Column(nullable = false, length = 20)
    private String position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmployeeRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmployeeStatus status;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "password_changed_at")
    private Instant passwordChangedAt;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    protected Employee() {
    }

    public boolean requiresPasswordChange() {
        return passwordChangedAt == null;
    }

    public boolean isLoginBlocked() {
        return status == EmployeeStatus.LOCKED || status == EmployeeStatus.RESIGNED;
    }

    /** 본인이 비밀번호를 바꿀 때. 계정을 ACTIVE로 만든다. */
    public void changePassword(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
        this.passwordChangedAt = Instant.now();
        this.status = EmployeeStatus.ACTIVE;
    }

    /** 인사팀이 초기 비밀번호를 다시 정할 때. 다음 로그인에 비밀번호 변경이 필요하도록 되돌린다. */
    public void resetPasswordByAdmin(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
        this.passwordChangedAt = null;
    }

    public void recordLogin() {
        this.lastLoginAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getEmployeeNo() {
        return employeeNo;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getName() {
        return name;
    }

    public Department getDepartment() {
        return department;
    }

    public String getPosition() {
        return position;
    }

    public EmployeeRole getRole() {
        return role;
    }

    public EmployeeStatus getStatus() {
        return status;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public Instant getPasswordChangedAt() {
        return passwordChangedAt;
    }

    public Instant getLastLoginAt() {
        return lastLoginAt;
    }
}
