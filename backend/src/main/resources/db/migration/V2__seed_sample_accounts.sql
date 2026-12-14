-- 3단계(인증) 개발용 샘플 데이터: 부서 3개와 역할별 계정 3개.
-- 초기 비밀번호는 전부 ondam1234! (BCrypt 해시). 운영 데이터가 아니라 로컬 개발·시연용입니다.

INSERT INTO department (name, sort_order) VALUES
    ('인사팀', 1),
    ('개발팀', 2),
    ('디자인팀', 3);

-- 비밀번호 바꾼 상태(ACTIVE, password_changed_at 채움): E2020001, E2021002
-- 첫 로그인 상태(INVITED, password_changed_at NULL): E2024007
INSERT INTO employee
    (employee_no, email, password_hash, name, dept_id, position, role, employment_type, status, hire_date, password_changed_at)
VALUES
    ('E2020001', 'e2020001@ondam.test', '$2y$10$ovjzjigPb91uKmAOL0p32.4sNE2phIMVSd9ip2xhLkeKMluLpLy.i',
     '박서준', (SELECT id FROM department WHERE name = '인사팀'), '매니저', 'ADMIN', 'REGULAR', 'ACTIVE',
     DATE '2020-01-02', now() - INTERVAL '30 days'),
    ('E2021002', 'e2021002@ondam.test', '$2y$10$ovjzjigPb91uKmAOL0p32.4sNE2phIMVSd9ip2xhLkeKMluLpLy.i',
     '이도현', (SELECT id FROM department WHERE name = '개발팀'), '팀장', 'TEAM_LEAD', 'REGULAR', 'ACTIVE',
     DATE '2021-02-01', now() - INTERVAL '30 days'),
    ('E2024007', 'e2024007@ondam.test', '$2y$10$ovjzjigPb91uKmAOL0p32.4sNE2phIMVSd9ip2xhLkeKMluLpLy.i',
     '김서연', (SELECT id FROM department WHERE name = '디자인팀'), '사원', 'MEMBER', 'REGULAR', 'INVITED',
     DATE '2024-07-01', NULL);
