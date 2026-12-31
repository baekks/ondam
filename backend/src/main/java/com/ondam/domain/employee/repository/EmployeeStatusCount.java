package com.ondam.domain.employee.repository;

import com.ondam.domain.employee.entity.EmployeeStatus;

public record EmployeeStatusCount(EmployeeStatus status, long count) {
}
