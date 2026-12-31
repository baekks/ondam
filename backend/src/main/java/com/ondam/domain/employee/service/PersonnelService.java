package com.ondam.domain.employee.service;

import com.ondam.domain.employee.dto.CreateEmployeeRequest;
import com.ondam.domain.employee.dto.EmployeeDetailResponse;
import com.ondam.domain.employee.dto.EmployeeListItemResponse;
import com.ondam.domain.employee.dto.EmployeeStatsResponse;
import com.ondam.domain.employee.dto.UpdateEmployeeRequest;
import com.ondam.domain.employee.entity.Department;
import com.ondam.domain.employee.entity.Employee;
import com.ondam.domain.employee.entity.EmployeeStatus;
import com.ondam.domain.employee.entity.PersonnelHistory;
import com.ondam.domain.employee.entity.PersonnelHistoryType;
import com.ondam.domain.employee.repository.DepartmentRepository;
import com.ondam.domain.employee.repository.EmployeeRepository;
import com.ondam.domain.employee.repository.EmployeeStatusCount;
import com.ondam.domain.employee.repository.PersonnelHistoryRepository;
import com.ondam.global.common.PageResponse;
import com.ondam.global.error.BusinessException;
import com.ondam.global.error.ErrorCode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 인사관리: 직원 목록·상세·추가·수정과 인사 이력. 로그인한 본인의 정보·비밀번호는 EmployeeService가 맡는다. */
@Service
@Transactional(readOnly = true)
public class PersonnelService {

    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");
    private static final Set<String> SORTABLE = Set.of("employeeNo", "name", "position", "hireDate", "createdAt");

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PersonnelHistoryRepository personnelHistoryRepository;
    private final DepartmentService departmentService;
    private final PasswordEncoder passwordEncoder;

    public PersonnelService(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            PersonnelHistoryRepository personnelHistoryRepository,
            DepartmentService departmentService,
            PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.personnelHistoryRepository = personnelHistoryRepository;
        this.departmentService = departmentService;
        this.passwordEncoder = passwordEncoder;
    }

    public PageResponse<EmployeeListItemResponse> search(
            Long deptId, String keyword, EmployeeStatus status, Pageable pageable) {
        if (!pageable.getSort().stream().allMatch(order -> SORTABLE.contains(order.getProperty()))) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "정렬할 수 없는 칸이에요");
        }
        return PageResponse.from(employeeRepository
                .search(deptId, escapeLike(keyword), status, pageable)
                .map(EmployeeListItemResponse::from));
    }

    public EmployeeDetailResponse getDetail(Long employeeId) {
        Employee employee = employeeRepository.findWithDepartmentAndManagerById(employeeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.EMPLOYEE_NOT_FOUND));
        return toDetail(employee);
    }

    public EmployeeStatsResponse getStatsByDepartment() {
        Map<EmployeeStatus, Long> counts = employeeRepository.countByStatus().stream()
                .collect(Collectors.toMap(EmployeeStatusCount::status, EmployeeStatusCount::count));
        return new EmployeeStatsResponse(
                counts.values().stream().mapToLong(Long::longValue).sum(),
                counts.getOrDefault(EmployeeStatus.ACTIVE, 0L),
                counts.getOrDefault(EmployeeStatus.ON_LEAVE, 0L),
                counts.getOrDefault(EmployeeStatus.INVITED, 0L),
                departmentService.getDepartments());
    }

    @Transactional
    public EmployeeDetailResponse create(CreateEmployeeRequest request) {
        String employeeNo = request.employeeNo().strip();
        String email = normalizeEmail(request.email());

        if (employeeRepository.existsByEmployeeNo(employeeNo)) {
            throw new BusinessException(ErrorCode.EMPLOYEE_NO_DUPLICATED);
        }
        if (employeeRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.EMAIL_DUPLICATED);
        }

        Employee employee = Employee.invite(
                employeeNo,
                request.name().strip(),
                email,
                passwordEncoder.encode(request.initialPassword()),
                getDepartment(request.deptId()),
                request.position().strip(),
                request.role(),
                request.employmentType(),
                request.hireDate());
        if (request.managerId() != null) {
            employee.assignManager(getEmployee(request.managerId()));
        }
        employee.changePhone(blankToNull(request.phone()));
        employee.changeExtension(blankToNull(request.extension()));
        employee.changeWorkLocation(blankToNull(request.workLocation()));
        employee.assignJobDuty(blankToNull(request.jobDuty()));

        saveAndCheckDuplicate(employee);
        personnelHistoryRepository.save(PersonnelHistory.hire(employee));
        return toDetail(employee);
    }

    @Transactional
    public EmployeeDetailResponse update(Long employeeId, UpdateEmployeeRequest request) {
        Employee employee = getEmployee(employeeId);
        LocalDate today = LocalDate.now(KOREA);

        if (request.name() != null) {
            employee.rename(request.name().strip());
        }
        if (request.email() != null) {
            String email = normalizeEmail(request.email());
            if (!email.equals(employee.getEmail())) {
                if (employeeRepository.existsByEmail(email)) {
                    throw new BusinessException(ErrorCode.EMAIL_DUPLICATED);
                }
                employee.changeEmail(email);
            }
        }
        if (request.deptId() != null) {
            moveDepartment(employee, request.deptId(), today);
        }
        if (request.position() != null) {
            changePosition(employee, request.position().strip(), today);
        }
        if (request.employmentType() != null) {
            employee.changeEmploymentType(request.employmentType());
        }
        if (request.hireDate() != null && !request.hireDate().equals(employee.getHireDate())) {
            employee.correctHireDate(request.hireDate());
            personnelHistoryRepository.findByEmployeeIdAndType(employeeId, PersonnelHistoryType.HIRE)
                    .forEach(history -> history.correctEffectiveDate(request.hireDate()));
        }
        if (request.removeManager()) {
            employee.removeManager();
        } else if (request.managerId() != null) {
            changeManager(employee, request.managerId());
        }
        if (request.phone() != null) {
            employee.changePhone(blankToNull(request.phone()));
        }
        if (request.extension() != null) {
            employee.changeExtension(blankToNull(request.extension()));
        }
        if (request.workLocation() != null) {
            employee.changeWorkLocation(blankToNull(request.workLocation()));
        }
        if (request.jobDuty() != null) {
            employee.assignJobDuty(blankToNull(request.jobDuty()));
        }

        saveAndCheckDuplicate(employee);
        return toDetail(employee);
    }

    private void moveDepartment(Employee employee, Long deptId, LocalDate today) {
        Department before = employee.getDepartment();
        if (before != null && before.getId().equals(deptId)) {
            return;
        }
        Department after = getDepartment(deptId);
        employee.moveTo(after);
        personnelHistoryRepository.save(PersonnelHistory.deptMove(
                employee, before != null ? before.getName() : null, after.getName(), today));
    }

    private void changePosition(Employee employee, String position, LocalDate today) {
        String before = employee.getPosition();
        if (before.equals(position)) {
            return;
        }
        employee.changePosition(position);
        personnelHistoryRepository.save(PersonnelHistory.promotion(employee, before, position, today));
    }

    /** 자기 자신이나 자기 아래 직원을 상사로 두면 보고 관계가 돌고 돌게 되므로 막는다. */
    private void changeManager(Employee employee, Long managerId) {
        Employee manager = getEmployee(managerId);
        for (Employee current = manager; current != null; current = current.getManager()) {
            if (current.getId().equals(employee.getId())) {
                throw new BusinessException(ErrorCode.INVALID_INPUT, "본인이나 본인 아래 직원은 직속 상사로 정할 수 없어요");
            }
        }
        employee.assignManager(manager);
    }

    /** 미리 검사해도 같은 순간에 두 요청이 들어올 수 있어서, DB UNIQUE 제약에 걸린 경우도 409로 바꾼다. */
    private void saveAndCheckDuplicate(Employee employee) {
        try {
            employeeRepository.saveAndFlush(employee);
        } catch (DataIntegrityViolationException e) {
            String cause = String.valueOf(e.getMostSpecificCause().getMessage());
            if (cause.contains("employee_employee_no_key")) {
                throw new BusinessException(ErrorCode.EMPLOYEE_NO_DUPLICATED);
            }
            if (cause.contains("employee_email_key")) {
                throw new BusinessException(ErrorCode.EMAIL_DUPLICATED);
            }
            throw e;
        }
    }

    private EmployeeDetailResponse toDetail(Employee employee) {
        return EmployeeDetailResponse.of(
                employee,
                personnelHistoryRepository.findByEmployeeIdOrderByEffectiveDateDescIdDesc(employee.getId()));
    }

    private Employee getEmployee(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.EMPLOYEE_NOT_FOUND));
    }

    private Department getDepartment(Long deptId) {
        return departmentRepository.findById(deptId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DEPARTMENT_NOT_FOUND));
    }

    private static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static String escapeLike(String keyword) {
        if (keyword == null) {
            return "";
        }
        return keyword.strip().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
