package com.ondam.domain.employee.service;

import com.ondam.domain.employee.dto.DepartmentResponse;
import com.ondam.domain.employee.repository.DepartmentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public List<DepartmentResponse> getDepartments() {
        return departmentRepository.findAllWithHeadcount().stream().map(DepartmentResponse::from).toList();
    }
}
