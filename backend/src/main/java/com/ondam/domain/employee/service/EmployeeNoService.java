package com.ondam.domain.employee.service;

import com.ondam.domain.employee.repository.EmployeeNoSequenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 사원번호 자동 채번: E + 입사 연도 4자리 + 그 해 순번 4자리. */
@Service
public class EmployeeNoService {

    private final EmployeeNoSequenceRepository sequenceRepository;

    public EmployeeNoService(EmployeeNoSequenceRepository sequenceRepository) {
        this.sequenceRepository = sequenceRepository;
    }

    /** 직원 저장과 같은 트랜잭션에서만 부른다. 저장이 실패하면 순번도 함께 되돌아간다. */
    @Transactional(propagation = Propagation.MANDATORY)
    public String issue(int hireYear) {
        sequenceRepository.insertIfAbsent(hireYear);
        return sequenceRepository.findByYear(hireYear).orElseThrow().issueNext();
    }
}
