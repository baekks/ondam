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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    @Column(nullable = false, length = 20)
    private String position;

    @Column(name = "job_duty", length = 100)
    private String jobDuty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmployeeRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false, length = 20)
    private EmploymentType employmentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmployeeStatus status;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(length = 20)
    private String phone;

    @Column(length = 10)
    private String extension;

    @Column(name = "work_location", length = 50)
    private String workLocation;

    @Column(name = "password_changed_at")
    private Instant passwordChangedAt;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    protected Employee() {
    }

    private Employee(
            String employeeNo, String name, String email, String passwordHash, Department department, String position,
            EmployeeRole role, EmploymentType employmentType, LocalDate hireDate) {
        this.employeeNo = employeeNo;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.department = department;
        this.position = position;
        this.role = role;
        this.employmentType = employmentType;
        this.hireDate = hireDate;
        this.status = EmployeeStatus.INVITED;
    }

    /** 인사팀이 새 계정을 만든다. INVITED이고 password_changed_at이 NULL이라 첫 로그인 때 비밀번호를 바꿔야 한다. */
    public static Employee invite(
            String employeeNo, String name, String email, String passwordHash, Department department, String position,
            EmployeeRole role, EmploymentType employmentType, LocalDate hireDate) {
        return new Employee(
                employeeNo, name, email, passwordHash, department, position, role, employmentType, hireDate);
    }

    public void rename(String name) {
        this.name = name;
    }

    public void changeEmail(String email) {
        this.email = email;
    }

    public void moveTo(Department department) {
        this.department = department;
    }

    public void changePosition(String position) {
        this.position = position;
    }

    public void changeEmploymentType(EmploymentType employmentType) {
        this.employmentType = employmentType;
    }

    public void correctHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public void assignManager(Employee manager) {
        this.manager = manager;
    }

    public void removeManager() {
        this.manager = null;
    }

    public void assignJobDuty(String jobDuty) {
        this.jobDuty = jobDuty;
    }

    public void changePhone(String phone) {
        this.phone = phone;
    }

    public void changeExtension(String extension) {
        this.extension = extension;
    }

    public void changeWorkLocation(String workLocation) {
        this.workLocation = workLocation;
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

    public Employee getManager() {
        return manager;
    }

    public String getPosition() {
        return position;
    }

    public String getJobDuty() {
        return jobDuty;
    }

    public EmploymentType getEmploymentType() {
        return employmentType;
    }

    public String getPhone() {
        return phone;
    }

    public String getExtension() {
        return extension;
    }

    public String getWorkLocation() {
        return workLocation;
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
