-- 4단계(인사) 개발용 샘플 데이터: 직원 10명과 인사 이력. 운영 데이터가 아니라 로컬 개발·시연용입니다.
-- 모두 ACTIVE이고 비밀번호는 V2와 같은 ondam1234! (BCrypt 해시). V2의 계정 3개는 바꾸지 않습니다.

INSERT INTO employee
    (employee_no, email, password_hash, name, dept_id, position, role, employment_type, status, hire_date,
     phone, extension, work_location, job_duty, password_changed_at)
SELECT v.employee_no, v.email, '$2y$10$ovjzjigPb91uKmAOL0p32.4sNE2phIMVSd9ip2xhLkeKMluLpLy.i',
       v.name, d.id, v.position, v.role, v.employment_type, 'ACTIVE', v.hire_date,
       v.phone, v.extension, v.work_location, v.job_duty, now() - INTERVAL '30 days'
FROM (VALUES
    ('E2018001', 'minseo.jang@ondam.test', '장민서', '인사팀', '팀장', 'TEAM_LEAD', 'REGULAR',
     DATE '2018-03-05', '010-0000-1001', '4101', '본사 3층 인사팀', '인사 총괄'),
    ('E2020010', 'yuna.jung@ondam.test', '정유나', '인사팀', '선임', 'MEMBER', 'REGULAR',
     DATE '2020-10-05', '010-0000-1002', '4102', '본사 3층 인사팀', '채용과 교육'),
    ('E2023002', 'doyun.kang@ondam.test', '강도윤', '인사팀', '사원', 'MEMBER', 'CONTRACT',
     DATE '2023-01-02', '010-0000-1003', '4103', '본사 3층 인사팀', '급여와 복리후생'),
    ('E2021005', 'jiho.han@ondam.test', '한지호', '개발팀', '매니저', 'MEMBER', 'REGULAR',
     DATE '2021-04-12', '010-0000-2001', '4201', '본사 4층 개발실', '서버 개발'),
    ('E2022003', 'minho.choi@ondam.test', '최민호', '개발팀', '선임', 'MEMBER', 'REGULAR',
     DATE '2022-04-11', '010-0000-2002', '4202', '본사 4층 개발실', '인프라 운영'),
    ('E2024002', 'jiwon.kim@ondam.test', '김지원', '개발팀', '사원', 'MEMBER', 'REGULAR',
     DATE '2024-03-04', '010-0000-2003', '4203', '본사 4층 개발실', '사내 서비스 프론트엔드'),
    ('E2026001', 'sua.oh@ondam.test', '오수아', '개발팀', '사원', 'MEMBER', 'INTERN',
     DATE '2026-09-01', '010-0000-2004', '4204', '본사 4층 개발실', '테스트 자동화'),
    ('E2019004', 'haeun.park@ondam.test', '박하은', '디자인팀', '팀장', 'TEAM_LEAD', 'REGULAR',
     DATE '2019-07-01', '010-0000-3001', '4301', '본사 4층 디자인실', '디자인 총괄'),
    ('E2022008', 'sohee.yoon@ondam.test', '윤소희', '디자인팀', '선임', 'MEMBER', 'REGULAR',
     DATE '2022-08-16', '010-0000-3002', '4302', '본사 4층 디자인실', '제품 디자인'),
    ('E2025003', 'junseo.lim@ondam.test', '임준서', '디자인팀', '사원', 'MEMBER', 'CONTRACT',
     DATE '2025-02-03', '010-0000-3003', '4303', '본사 4층 디자인실', '브랜드 디자인')
) AS v(employee_no, email, name, dept_name, position, role, employment_type,
       hire_date, phone, extension, work_location, job_duty)
JOIN department d ON d.name = v.dept_name;

-- 직속 상사: 새로 넣은 직원만, 같은 부서 팀장으로 정한다 (개발팀 팀장은 V2의 E2021002).
UPDATE employee e
SET manager_id = m.id
FROM (VALUES
    ('E2020010', 'E2018001'), ('E2023002', 'E2018001'),
    ('E2021005', 'E2021002'), ('E2022003', 'E2021002'), ('E2024002', 'E2021002'), ('E2026001', 'E2021002'),
    ('E2022008', 'E2019004'), ('E2025003', 'E2019004')
) AS v(employee_no, manager_no)
JOIN employee m ON m.employee_no = v.manager_no
WHERE e.employee_no = v.employee_no;

INSERT INTO personnel_history (employee_id, type, content, effective_date)
SELECT e.id, v.type, v.content, v.effective_date
FROM (VALUES
    ('E2018001', 'HIRE', '인사팀 배치 · 선임', DATE '2018-03-05'),
    ('E2020010', 'HIRE', '인사팀 배치 · 사원', DATE '2020-10-05'),
    ('E2023002', 'HIRE', '인사팀 배치 · 사원', DATE '2023-01-02'),
    ('E2021005', 'HIRE', '개발팀 배치 · 선임', DATE '2021-04-12'),
    ('E2022003', 'HIRE', '개발팀 배치 · 사원', DATE '2022-04-11'),
    ('E2024002', 'HIRE', '개발팀 배치 · 사원', DATE '2024-03-04'),
    ('E2026001', 'HIRE', '개발팀 배치 · 사원', DATE '2026-09-01'),
    ('E2019004', 'HIRE', '디자인팀 배치 · 매니저', DATE '2019-07-01'),
    ('E2022008', 'HIRE', '개발팀 배치 · 사원', DATE '2022-08-16'),
    ('E2025003', 'HIRE', '디자인팀 배치 · 사원', DATE '2025-02-03'),
    ('E2018001', 'PROMOTION', '선임 → 팀장', DATE '2022-01-03'),
    ('E2020010', 'PROMOTION', '사원 → 선임', DATE '2024-01-02'),
    ('E2021005', 'PROMOTION', '선임 → 매니저', DATE '2025-01-02'),
    ('E2022003', 'PROMOTION', '사원 → 선임', DATE '2025-01-02'),
    ('E2019004', 'PROMOTION', '매니저 → 팀장', DATE '2023-01-02'),
    ('E2022008', 'DEPT_MOVE', '개발팀 → 디자인팀', DATE '2023-07-03'),
    ('E2022008', 'PROMOTION', '사원 → 선임', DATE '2025-07-01'),
    ('E2024002', 'PROBATION_END', '정규직 전환', DATE '2024-09-02'),
    ('E2024002', 'AWARD', '사내 해커톤 우수상', DATE '2025-03-14')
) AS v(employee_no, type, content, effective_date)
JOIN employee e ON e.employee_no = v.employee_no;
