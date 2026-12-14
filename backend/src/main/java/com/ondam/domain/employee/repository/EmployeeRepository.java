package com.ondam.domain.employee.repository;

import com.ondam.domain.employee.entity.Employee;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmployeeNo(String employeeNo);

    boolean existsByIdAndPasswordChangedAtIsNull(Long id);
}
