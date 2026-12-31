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
import java.time.LocalDate;

/** 인사 이력. 내용에는 그때의 부서·직급 이름을 글자로 남겨서, 나중에 이름이 바뀌어도 기록은 그대로 둔다. */
@Entity
@Table(name = "personnel_history")
public class PersonnelHistory extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PersonnelHistoryType type;

    @Column(nullable = false, length = 200)
    private String content;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    protected PersonnelHistory() {
    }

    private PersonnelHistory(Employee employee, PersonnelHistoryType type, String content, LocalDate effectiveDate) {
        this.employee = employee;
        this.type = type;
        this.content = content;
        this.effectiveDate = effectiveDate;
    }

    public static PersonnelHistory hire(Employee employee) {
        String content = employee.getDepartment().getName() + " 배치 · " + employee.getPosition();
        return new PersonnelHistory(employee, PersonnelHistoryType.HIRE, content, employee.getHireDate());
    }

    public static PersonnelHistory deptMove(Employee employee, String fromDept, String toDept, LocalDate date) {
        String content = (fromDept == null ? "부서 없음" : fromDept) + " → " + toDept;
        return new PersonnelHistory(employee, PersonnelHistoryType.DEPT_MOVE, content, date);
    }

    public static PersonnelHistory promotion(Employee employee, String fromPosition, String toPosition, LocalDate date) {
        return new PersonnelHistory(
                employee, PersonnelHistoryType.PROMOTION, fromPosition + " → " + toPosition, date);
    }

    /** 입사일을 바로잡으면 입사 이력의 날짜도 같이 맞춘다. */
    public void correctEffectiveDate(LocalDate date) {
        this.effectiveDate = date;
    }

    public Long getId() {
        return id;
    }

    public PersonnelHistoryType getType() {
        return type;
    }

    public String getContent() {
        return content;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }
}
