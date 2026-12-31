package com.ondam.domain.employee.repository;

import com.ondam.domain.employee.entity.EmployeeNoSequence;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeNoSequenceRepository extends JpaRepository<EmployeeNoSequence, Integer> {

    /** 그 해의 행이 없을 때만 만든다. 두 요청이 동시에 만들어도 오류가 나지 않는다. */
    @Modifying
    @Query(
            value = "INSERT INTO employee_no_sequence (year, last_seq) VALUES (:year, 0) ON CONFLICT (year) DO NOTHING",
            nativeQuery = true)
    void insertIfAbsent(@Param("year") int year);

    /** 행을 잠그고 읽는다(SELECT ... FOR UPDATE). 트랜잭션이 끝날 때까지 같은 해의 다른 요청은 기다린다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EmployeeNoSequence> findByYear(Integer year);
}
