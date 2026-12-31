package com.ondam.domain.employee.repository;

import com.ondam.domain.employee.entity.PersonnelHistory;
import com.ondam.domain.employee.entity.PersonnelHistoryType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonnelHistoryRepository extends JpaRepository<PersonnelHistory, Long> {

    List<PersonnelHistory> findByEmployeeIdOrderByEffectiveDateDescIdDesc(Long employeeId);

    List<PersonnelHistory> findByEmployeeIdAndType(Long employeeId, PersonnelHistoryType type);
}
