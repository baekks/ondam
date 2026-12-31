package com.ondam.domain.employee.repository;

import com.ondam.domain.employee.entity.Employee;
import com.ondam.domain.employee.entity.EmployeeStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmployeeNo(String employeeNo);

    boolean existsByIdAndPasswordChangedAtIsNull(Long id);

    boolean existsByEmployeeNo(String employeeNo);

    boolean existsByEmail(String email);

    /** status를 안 주면 퇴사자를 뺀 전체. keyword는 LIKE 특수 문자를 \\로 막아서 넘긴다(없으면 빈 글자). */
    @EntityGraph(attributePaths = "department")
    @Query("""
            select e from Employee e
            where (:deptId is null or e.department.id = :deptId)
              and (e.status = :status
                   or (:status is null
                       and e.status <> com.ondam.domain.employee.entity.EmployeeStatus.RESIGNED))
              and (lower(e.name) like lower(concat('%', :keyword, '%')) escape '\\'
                   or lower(e.employeeNo) like lower(concat('%', :keyword, '%')) escape '\\')
            """)
    Page<Employee> search(
            @Param("deptId") Long deptId,
            @Param("keyword") String keyword,
            @Param("status") EmployeeStatus status,
            Pageable pageable);

    @EntityGraph(attributePaths = {"department", "manager"})
    Optional<Employee> findWithDepartmentAndManagerById(Long id);

    @Query("""
            select new com.ondam.domain.employee.repository.EmployeeStatusCount(e.status, count(e))
            from Employee e
            where e.status <> com.ondam.domain.employee.entity.EmployeeStatus.RESIGNED
            group by e.status
            """)
    List<EmployeeStatusCount> countByStatus();
}
