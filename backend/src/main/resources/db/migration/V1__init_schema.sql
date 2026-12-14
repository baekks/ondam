-- Ondam 그룹웨어 초기 스키마 (PostgreSQL 16)
-- 개발 문서 8장 테이블 목록 31개와 맞춤. Flyway 첫 파일로 쓸 수 있게 V1__init_schema.sql 이름을 씀.
-- 규칙: 기본 키 BIGINT IDENTITY, 시간 timestamptz, 상태 값 varchar (JPA @Enumerated(EnumType.STRING))

CREATE EXTENSION IF NOT EXISTS btree_gist;

-- =========================================================
-- 조직·계정
-- =========================================================
CREATE TABLE department (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    parent_id   BIGINT       REFERENCES department(id),
    sort_order  INT          NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE employee (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_no         VARCHAR(20)  NOT NULL UNIQUE,
    email               VARCHAR(100) NOT NULL UNIQUE,
    password_hash       VARCHAR(100),                       -- 초대 수락 전에는 NULL
    name                VARCHAR(30)  NOT NULL,
    dept_id             BIGINT       REFERENCES department(id),
    manager_id          BIGINT       REFERENCES employee(id),
    position            VARCHAR(20)  NOT NULL,              -- 사원, 선임, 매니저, 팀장
    job_duty            VARCHAR(100),
    role                VARCHAR(20)  NOT NULL DEFAULT 'MEMBER'
                        CHECK (role IN ('ADMIN', 'TEAM_LEAD', 'MEMBER')),
    employment_type     VARCHAR(20)  NOT NULL DEFAULT 'REGULAR'
                        CHECK (employment_type IN ('REGULAR', 'CONTRACT', 'INTERN')),
    status              VARCHAR(20)  NOT NULL DEFAULT 'INVITED'
                        CHECK (status IN ('INVITED', 'ACTIVE', 'ON_LEAVE', 'LOCKED', 'RESIGNED')),
    hire_date           DATE         NOT NULL,
    phone               VARCHAR(20),
    extension           VARCHAR(10),
    work_location       VARCHAR(50),
    profile_image_id    BIGINT,                             -- FK는 attachment 생성 뒤에 추가
    password_changed_at TIMESTAMPTZ,
    last_login_at       TIMESTAMPTZ,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_employee_dept ON employee(dept_id);

CREATE TABLE refresh_token (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id  BIGINT       NOT NULL REFERENCES employee(id) ON DELETE CASCADE,
    token_hash   VARCHAR(100) NOT NULL UNIQUE,
    remember_me  BOOLEAN      NOT NULL DEFAULT FALSE,
    expires_at   TIMESTAMPTZ  NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_refresh_token_employee ON refresh_token(employee_id);

CREATE TABLE account_token (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id  BIGINT       NOT NULL REFERENCES employee(id) ON DELETE CASCADE,
    type         VARCHAR(20)  NOT NULL CHECK (type IN ('INVITE', 'PASSWORD_RESET')),
    token_hash   VARCHAR(100) NOT NULL UNIQUE,
    expires_at   TIMESTAMPTZ  NOT NULL,
    used_at      TIMESTAMPTZ,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE personnel_history (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id     BIGINT       NOT NULL REFERENCES employee(id),
    type            VARCHAR(20)  NOT NULL
                    CHECK (type IN ('HIRE', 'PROBATION_END', 'DEPT_MOVE', 'PROMOTION', 'AWARD', 'LEAVE_OF_ABSENCE', 'RESIGN')),
    content         VARCHAR(200) NOT NULL,
    effective_date  DATE         NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_personnel_history_employee ON personnel_history(employee_id, effective_date DESC);

CREATE TABLE notification_setting (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id  BIGINT       NOT NULL REFERENCES employee(id) ON DELETE CASCADE,
    type         VARCHAR(30)  NOT NULL,                     -- APPROVAL, SCHEDULE, MESSENGER, NOTICE
    enabled      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (employee_id, type)
);

-- =========================================================
-- 공통: 파일
-- =========================================================
CREATE TABLE attachment (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_type     VARCHAR(30)  NOT NULL,   -- APPROVAL, EXPENSE_PROOF, PROFILE, CHAT, NOTICE, SCHEDULE, ASSET
    owner_id       BIGINT,                  -- 올린 직후에는 NULL, 글 저장 때 채움
    original_name  VARCHAR(255) NOT NULL,
    stored_path    VARCHAR(500) NOT NULL,
    size           BIGINT       NOT NULL,
    content_type   VARCHAR(100) NOT NULL,
    uploaded_by    BIGINT       NOT NULL REFERENCES employee(id),
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_attachment_owner ON attachment(owner_type, owner_id);

ALTER TABLE employee
    ADD CONSTRAINT fk_employee_profile_image FOREIGN KEY (profile_image_id) REFERENCES attachment(id);

-- =========================================================
-- 근태·연차
-- =========================================================
CREATE TABLE attendance (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id   BIGINT       NOT NULL REFERENCES employee(id),
    work_date     DATE         NOT NULL,
    check_in_at   TIMESTAMPTZ,
    check_out_at  TIMESTAMPTZ,
    status        VARCHAR(20)  NOT NULL DEFAULT 'NORMAL'
                  CHECK (status IN ('NORMAL', 'LATE', 'EARLY_LEAVE', 'ABSENT', 'ON_LEAVE')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (employee_id, work_date)
);

CREATE TABLE leave_balance (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id  BIGINT        NOT NULL REFERENCES employee(id),
    year         INT           NOT NULL,
    total_days   NUMERIC(4,1)  NOT NULL,
    used_days    NUMERIC(4,1)  NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    UNIQUE (employee_id, year),
    CHECK (used_days <= total_days)
);

-- =========================================================
-- 전자결재 (leave_request가 결재 문서를 가리키므로 먼저 만듦)
-- =========================================================
CREATE TABLE approval_document (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    doc_no              VARCHAR(30)  UNIQUE,                -- 예: 2026-1214, 상신할 때 발급
    type                VARCHAR(20)  NOT NULL
                        CHECK (type IN ('DRAFT_PROPOSAL', 'PURCHASE', 'EXPENSE', 'REPORT', 'ATTENDANCE')),
    title               VARCHAR(200) NOT NULL,
    drafter_id          BIGINT       NOT NULL REFERENCES employee(id),
    status              VARCHAR(20)  NOT NULL DEFAULT 'DRAFT'
                        CHECK (status IN ('DRAFT', 'IN_PROGRESS', 'APPROVED', 'REJECTED', 'CANCELED')),
    content             JSONB        NOT NULL DEFAULT '{}'::jsonb,
    current_step        INT,
    linked_document_id  BIGINT       REFERENCES approval_document(id),
    handover_id         BIGINT       REFERENCES employee(id),
    retention_years     INT          NOT NULL DEFAULT 5,
    share_scope         VARCHAR(20)  NOT NULL DEFAULT 'LINE'
                        CHECK (share_scope IN ('LINE', 'DEPARTMENT', 'ALL')),
    submitted_at        TIMESTAMPTZ,
    completed_at        TIMESTAMPTZ,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_approval_document_drafter ON approval_document(drafter_id, status);

CREATE TABLE approval_line (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    document_id  BIGINT       NOT NULL REFERENCES approval_document(id) ON DELETE CASCADE,
    step_order   INT          NOT NULL,
    line_type    VARCHAR(20)  NOT NULL
                 CHECK (line_type IN ('DRAFT', 'REVIEW', 'APPROVE', 'CONFIRM', 'AGREE')),
    approver_id  BIGINT       NOT NULL REFERENCES employee(id),
    status       VARCHAR(20)  NOT NULL DEFAULT 'WAITING'
                 CHECK (status IN ('WAITING', 'PENDING', 'APPROVED', 'REJECTED')),
    comment      TEXT,
    acted_at     TIMESTAMPTZ,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (document_id, step_order)
);
CREATE INDEX idx_approval_line_approver ON approval_line(approver_id, status);

CREATE TABLE approval_reference (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    document_id  BIGINT       NOT NULL REFERENCES approval_document(id) ON DELETE CASCADE,
    employee_id  BIGINT       NOT NULL REFERENCES employee(id),
    read_at      TIMESTAMPTZ,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (document_id, employee_id)
);

CREATE TABLE approval_comment (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    document_id  BIGINT       NOT NULL REFERENCES approval_document(id) ON DELETE CASCADE,
    author_id    BIGINT       NOT NULL REFERENCES employee(id),
    content      TEXT         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_approval_comment_document ON approval_comment(document_id, created_at);

CREATE TABLE leave_request (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id           BIGINT        NOT NULL REFERENCES employee(id),
    type                  VARCHAR(20)   NOT NULL
                          CHECK (type IN ('ANNUAL', 'HALF_AM', 'HALF_PM', 'SICK', 'FAMILY_EVENT')),
    start_date            DATE          NOT NULL,
    end_date              DATE          NOT NULL,
    days                  NUMERIC(4,1)  NOT NULL,
    reason                VARCHAR(500),
    handover_id           BIGINT        REFERENCES employee(id),
    approval_document_id  BIGINT        UNIQUE REFERENCES approval_document(id),
    status                VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                          CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELED')),
    created_at            TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CHECK (end_date >= start_date)
);
CREATE INDEX idx_leave_request_period ON leave_request(start_date, end_date);

-- =========================================================
-- 회의실 예약
-- =========================================================
CREATE TABLE meeting_room (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    capacity    INT          NOT NULL,
    location    VARCHAR(100),
    equipment   VARCHAR(200),
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE reservation (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    room_id         BIGINT       NOT NULL REFERENCES meeting_room(id),
    organizer_id    BIGINT       NOT NULL REFERENCES employee(id),
    title           VARCHAR(100) NOT NULL,
    agenda          TEXT,
    start_at        TIMESTAMPTZ  NOT NULL,
    end_at          TIMESTAMPTZ  NOT NULL,
    repeat_rule     VARCHAR(100),                           -- 예: WEEKLY;COUNT=4 (반복이면 한 건씩 펼쳐 저장)
    remind_minutes  INT          DEFAULT 10,
    status          VARCHAR(20)  NOT NULL DEFAULT 'CONFIRMED'
                    CHECK (status IN ('CONFIRMED', 'CANCELED')),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CHECK (end_at > start_at),
    CONSTRAINT ex_reservation_no_overlap
        EXCLUDE USING gist (room_id WITH =, tstzrange(start_at, end_at) WITH &&)
        WHERE (status = 'CONFIRMED')
);
CREATE INDEX idx_reservation_organizer ON reservation(organizer_id, start_at);

CREATE TABLE reservation_attendee (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reservation_id  BIGINT       NOT NULL REFERENCES reservation(id) ON DELETE CASCADE,
    employee_id     BIGINT       NOT NULL REFERENCES employee(id),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (reservation_id, employee_id)
);

-- =========================================================
-- 비품
-- =========================================================
CREATE TABLE supply_item (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category      VARCHAR(30)  NOT NULL,
    name          VARCHAR(100) NOT NULL,
    asset_prefix  VARCHAR(5),                               -- NB, MN, AC, FN (tracking = ASSET일 때)
    tracking      VARCHAR(10)  NOT NULL DEFAULT 'ASSET' CHECK (tracking IN ('ASSET', 'STOCK')),
    stock         INT          NOT NULL DEFAULT 0 CHECK (stock >= 0),  -- tracking = STOCK일 때만 씀
    image_id      BIGINT       REFERENCES attachment(id),
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE asset (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    item_id         BIGINT       NOT NULL REFERENCES supply_item(id),
    asset_no        VARCHAR(20)  NOT NULL UNIQUE,           -- 예: NB-2026-001
    serial_no       VARCHAR(100),
    manufacturer    VARCHAR(50),
    model           VARCHAR(100),
    spec            VARCHAR(300),
    purchased_at    DATE,
    vendor          VARCHAR(100),
    warranty_until  DATE,
    location        VARCHAR(100),
    status          VARCHAR(20)  NOT NULL DEFAULT 'IN_STOCK'
                    CHECK (status IN ('IN_STOCK', 'IN_USE', 'RETURN_REQUESTED', 'REPAIR', 'DISPOSED')),
    holder_id       BIGINT       REFERENCES employee(id),
    memo            TEXT,
    image_id        BIGINT       REFERENCES attachment(id),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_asset_holder ON asset(holder_id);
CREATE INDEX idx_asset_item_status ON asset(item_id, status);

CREATE TABLE supply_request (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    item_id       BIGINT       NOT NULL REFERENCES supply_item(id),
    requester_id  BIGINT       NOT NULL REFERENCES employee(id),
    quantity      INT          NOT NULL DEFAULT 1 CHECK (quantity > 0),
    purpose       VARCHAR(500),
    desired_date  DATE,
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING'
                  CHECK (status IN ('PENDING', 'APPROVED', 'ISSUED', 'REJECTED', 'CANCELED')),
    reviewed_by   BIGINT       REFERENCES employee(id),     -- 팀장 검토
    handled_by    BIGINT       REFERENCES employee(id),     -- 관리자 지급
    asset_id      BIGINT       REFERENCES asset(id),        -- 지급한 자산
    reject_reason VARCHAR(500),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_supply_request_requester ON supply_request(requester_id, status);

CREATE TABLE asset_history (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    asset_id     BIGINT       NOT NULL REFERENCES asset(id),
    action       VARCHAR(20)  NOT NULL
                 CHECK (action IN ('REGISTER', 'ASSIGN', 'RETURN_REQUEST', 'RETURN', 'REPAIR', 'DISPOSE')),
    employee_id  BIGINT       REFERENCES employee(id),      -- 받은 사람 또는 반납한 사람
    actor_id     BIGINT       NOT NULL REFERENCES employee(id),
    memo         VARCHAR(500),
    acted_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_asset_history_asset ON asset_history(asset_id, acted_at DESC);

-- =========================================================
-- 일정
-- =========================================================
CREATE TABLE schedule (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id        BIGINT       NOT NULL REFERENCES employee(id),
    scope           VARCHAR(20)  NOT NULL CHECK (scope IN ('PERSONAL', 'TEAM', 'COMPANY')),
    dept_id         BIGINT       REFERENCES department(id),
    category        VARCHAR(20),                            -- MEETING, EXTERNAL, EDUCATION 등
    title           VARCHAR(100) NOT NULL,
    description     TEXT,
    location        VARCHAR(100),
    reservation_id  BIGINT       REFERENCES reservation(id),
    start_at        TIMESTAMPTZ  NOT NULL,
    end_at          TIMESTAMPTZ  NOT NULL,
    all_day         BOOLEAN      NOT NULL DEFAULT FALSE,
    repeat_rule     VARCHAR(100),
    remind_minutes  INT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CHECK (end_at >= start_at),
    CHECK (scope <> 'TEAM' OR dept_id IS NOT NULL)
);
CREATE INDEX idx_schedule_period ON schedule(start_at, end_at);

CREATE TABLE schedule_attendee (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    schedule_id  BIGINT       NOT NULL REFERENCES schedule(id) ON DELETE CASCADE,
    employee_id  BIGINT       NOT NULL REFERENCES employee(id),
    response     VARCHAR(20)  NOT NULL DEFAULT 'NONE'
                 CHECK (response IN ('NONE', 'ACCEPTED', 'DECLINED', 'TENTATIVE')),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (schedule_id, employee_id)
);

-- =========================================================
-- 공지·알림
-- =========================================================
CREATE TABLE notice (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category       VARCHAR(20)  NOT NULL,                   -- 인사, 총무, 행사, 시스템 등
    title          VARCHAR(200) NOT NULL,
    content        TEXT         NOT NULL,
    pinned         BOOLEAN      NOT NULL DEFAULT FALSE,
    notify_all     BOOLEAN      NOT NULL DEFAULT FALSE,
    allow_comment  BOOLEAN      NOT NULL DEFAULT TRUE,
    target_scope   VARCHAR(20)  NOT NULL DEFAULT 'ALL' CHECK (target_scope IN ('ALL', 'DEPARTMENT')),
    status         VARCHAR(20)  NOT NULL DEFAULT 'PUBLISHED' CHECK (status IN ('SCHEDULED', 'PUBLISHED')),
    publish_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    author_id      BIGINT       NOT NULL REFERENCES employee(id),
    view_count     INT          NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_notice_list ON notice(status, pinned DESC, publish_at DESC);

CREATE TABLE notice_read (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    notice_id    BIGINT       NOT NULL REFERENCES notice(id) ON DELETE CASCADE,
    employee_id  BIGINT       NOT NULL REFERENCES employee(id),
    read_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (notice_id, employee_id)
);

CREATE TABLE notice_comment (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    notice_id   BIGINT       NOT NULL REFERENCES notice(id) ON DELETE CASCADE,
    author_id   BIGINT       NOT NULL REFERENCES employee(id),
    content     TEXT         NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE notice_target_dept (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    notice_id   BIGINT       NOT NULL REFERENCES notice(id) ON DELETE CASCADE,
    dept_id     BIGINT       NOT NULL REFERENCES department(id),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (notice_id, dept_id)
);

CREATE TABLE notification (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    receiver_id  BIGINT       NOT NULL REFERENCES employee(id),
    type         VARCHAR(30)  NOT NULL,      -- APPROVAL_TURN, APPROVAL_RESULT, LEAVE_RESULT, SCHEDULE_REMIND, MENTION, NOTICE 등
    category     VARCHAR(20)  NOT NULL CHECK (category IN ('APPROVAL', 'SCHEDULE', 'MESSENGER', 'NOTICE', 'SYSTEM')),
    title        VARCHAR(200) NOT NULL,
    link_url     VARCHAR(300),
    read_at      TIMESTAMPTZ,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_notification_receiver ON notification(receiver_id, read_at, created_at DESC);

-- =========================================================
-- 메신저
-- =========================================================
CREATE TABLE chat_room (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type             VARCHAR(20)  NOT NULL CHECK (type IN ('DIRECT', 'GROUP', 'CHANNEL', 'ANNOUNCEMENT')),
    name             VARCHAR(100),
    description      VARCHAR(300),
    last_message_at  TIMESTAMPTZ,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE chat_message (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    room_id        BIGINT       NOT NULL REFERENCES chat_room(id),
    sender_id      BIGINT       NOT NULL REFERENCES employee(id),
    type           VARCHAR(20)  NOT NULL DEFAULT 'TEXT' CHECK (type IN ('TEXT', 'FILE', 'SYSTEM')),
    content        TEXT,
    attachment_id  BIGINT       REFERENCES attachment(id),
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_chat_message_room ON chat_message(room_id, id DESC);

CREATE TABLE chat_room_member (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    room_id               BIGINT       NOT NULL REFERENCES chat_room(id) ON DELETE CASCADE,
    employee_id           BIGINT       NOT NULL REFERENCES employee(id),
    last_read_message_id  BIGINT       REFERENCES chat_message(id),
    joined_at             TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (room_id, employee_id)
);
CREATE INDEX idx_chat_room_member_employee ON chat_room_member(employee_id);
