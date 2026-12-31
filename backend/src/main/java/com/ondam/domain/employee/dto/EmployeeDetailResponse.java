package com.ondam.domain.employee.dto;

import com.ondam.domain.employee.entity.Employee;
import com.ondam.domain.employee.entity.EmployeeRole;
import com.ondam.domain.employee.entity.EmployeeStatus;
import com.ondam.domain.employee.entity.EmploymentType;
import com.ondam.domain.employee.entity.PersonnelHistory;
import java.time.LocalDate;
import java.util.List;

/** GET /api/employees/{id} 응답. leaveBalances는 7단계, assets는 10단계에서 채운다. 지금은 늘 빈 목록이다. */
public record EmployeeDetailResponse(
        Long id,
        String employeeNo,
        String name,
        String email,
        Long deptId,
        String deptName,
        String position,
        EmployeeRole role,
        EmploymentType employmentType,
        EmployeeStatus status,
        LocalDate hireDate,
        String phone,
        String extension,
        String workLocation,
        String jobDuty,
        ManagerResponse manager,
        List<PersonnelHistoryResponse> personnelHistory,
        List<Object> leaveBalances,
        List<Object> assets) {

    public record ManagerResponse(Long id, String name, String position) {
    }

    public static EmployeeDetailResponse of(Employee employee, List<PersonnelHistory> history) {
        var department = employee.getDepartment();
        var manager = employee.getManager();
        return new EmployeeDetailResponse(
                employee.getId(),
                employee.getEmployeeNo(),
                employee.getName(),
                employee.getEmail(),
                department != null ? department.getId() : null,
                department != null ? department.getName() : null,
                employee.getPosition(),
                employee.getRole(),
                employee.getEmploymentType(),
                employee.getStatus(),
                employee.getHireDate(),
                employee.getPhone(),
                employee.getExtension(),
                employee.getWorkLocation(),
                employee.getJobDuty(),
                manager != null ? new ManagerResponse(manager.getId(), manager.getName(), manager.getPosition()) : null,
                history.stream().map(PersonnelHistoryResponse::from).toList(),
                List.of(),
                List.of());
    }
}
