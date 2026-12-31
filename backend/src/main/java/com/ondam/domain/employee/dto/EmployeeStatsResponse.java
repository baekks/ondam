package com.ondam.domain.employee.dto;

import java.util.List;

/** GET /api/employees/stats/by-department 응답. 퇴사자는 빼고 센다. */
public record EmployeeStatsResponse(
        long totalCount, long activeCount, long onLeaveCount, long invitedCount, List<DepartmentResponse> departments) {
}
