-- 사원번호 자동 채번: E + 입사 연도 4자리 + 그 해 순번 4자리 (예: E20270001).

CREATE TABLE employee_no_sequence (
    year      INT  PRIMARY KEY,
    last_seq  INT  NOT NULL
);

-- 예전 형식(순번 3자리)만 4자리로 바꾼다: E2020001 → E20200001. 다른 모양의 번호는 그대로 둔다.
UPDATE employee
SET employee_no = substr(employee_no, 1, 5) || '0' || substr(employee_no, 6)
WHERE employee_no ~ '^E[0-9]{7}$';

-- 다음 번호가 이미 쓰는 번호와 겹치지 않도록 연도별 마지막 순번을 채운다.
INSERT INTO employee_no_sequence (year, last_seq)
SELECT substr(employee_no, 2, 4)::INT, max(substr(employee_no, 6, 4)::INT)
FROM employee
WHERE employee_no ~ '^E[0-9]{8}$'
GROUP BY substr(employee_no, 2, 4)::INT;
