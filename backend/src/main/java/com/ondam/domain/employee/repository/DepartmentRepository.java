package com.ondam.domain.employee.repository;

import com.ondam.domain.employee.entity.Department;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    /** 직원이 없는 부서도 0명으로 나온다. */
    @Query("""
            select new com.ondam.domain.employee.repository.DepartmentHeadcount(d.id, d.name, count(e.id))
            from Department d
            left join Employee e on e.department = d
                and e.status <> com.ondam.domain.employee.entity.EmployeeStatus.RESIGNED
            group by d.id, d.name, d.sortOrder
            order by d.sortOrder, d.id
            """)
    List<DepartmentHeadcount> findAllWithHeadcount();
}
