# Ondam (온담) 그룹웨어 — Claude Code 작업 안내

포트폴리오용 사내 그룹웨어. 인사·연차, 회의실 예약, 비품, 일정, 전자결재, 공지, 사내 메신저(실시간)를 만든다.
기준 문서는 "Ondam 개발 문서"(Claude Doc)이고, 이 파일은 그 문서의 요약이다. 문서와 다르게 해야 할 것 같으면 바꾸기 전에 먼저 물어본다.

## 실행

- DB: `docker compose up -d`. 접속 정보 localhost:5433, DB·계정·비밀번호 모두 `ondam` (맥에 직접 설치한 PostgreSQL 16을 쓰면 보통 5432라 환경 변수로 접속 정보를 맞춘다)
- 서버: `cd backend && ./gradlew bootRun` (8080), 테스트 `./gradlew test`
- 화면: `cd frontend && npm run dev` (5173). `/api`, `/ws`는 Vite 프록시가 8080으로 넘긴다
- 화면 확인: `npm run build`(타입 검사 포함), `npm run lint`(oxlint), `npm run format`(Prettier)

## 기술 스택

- 프론트: React 19, TypeScript, Vite, CSS Modules + `src/styles/tokens.css`
- 서버: Spring Boot 3.5 (Java 17), Spring Data JPA, Flyway, PostgreSQL 16
- 로그인: Spring Security + JWT / 메신저·실시간 알림: Spring WebSocket + STOMP (Simple Broker)
- 아직 안 넣은 것: @stomp/stompjs. 메신저(12단계)를 만드는 단계에서 추가한다

## Figma

- Components·개발 스펙(2단계에서 씀): `3xytRjyE6C20HWh7kAGsJ2`, Components 보드 노드 `3:2`, 개발 스펙 프레임 노드 `99:26`
- 화면 디자인(Screens, 3단계부터 씀): `uD0XQqaJGYHyZyCeomBZvh`, Screens 페이지 노드 `2:3`

## 폴더 구조

```
frontend/src/
├─ app/          App.tsx, router.tsx(라우트·가드), providers.tsx(QueryClient, STOMP)
├─ styles/       tokens.css(Figma 그대로, 수정 금지), global.css
├─ shared/       api/client.ts, ws/stomp.ts, ui/(Button, Input, Badge, Avatar, StatCard, EmptyState, Icon),
│                layout/(Sidebar, TopBar, AppLayout, MobileTabBar), hooks/, utils/
│                platform/(브라우저 전용 처리: localStorage 등은 여기에만 둔다. 나중에 PC·모바일 앱으로 감쌀 때 바꿀 곳)
├─ stores/       authStore.ts (Zustand: 토큰, 내 정보)
└─ features/     auth, dashboard, hr, reservation, supplies, schedule, messenger, approval,
                 notice, notification, search, mypage
                 → 각 폴더는 api.ts(API 호출 + Query 훅), types.ts, pages/, components/

backend/src/main/java/com/ondam/
├─ global/       config/, security/, error/(ErrorCode, BusinessException, GlobalExceptionHandler),
│                common/(BaseTimeEntity, PageResponse), health/
└─ domain/       auth, employee, attendance, reservation, supply, schedule, approval, notice,
                 chat, notification, file, search, dashboard
                 → 각 도메인은 controller/, service/, repository/, entity/, dto/
```

## 프론트 규칙

- 색·간격·글꼴은 tokens.css 변수만 쓴다. 색 값을 직접 쓰지 않는다. 글자는 `.text-heading-h1` 같은 글자 스타일 클래스를 쓴다
- 컴포넌트와 파일 이름은 PascalCase, 훅은 useXxx, 나머지는 camelCase
- 서버 데이터는 TanStack Query, 화면 전체가 쓰는 값(로그인 정보)만 Zustand
- API 호출은 features/*/api.ts 안에만 둔다. 컴포넌트에서 직접 호출하지 않는다
- Figma 부품은 shared/ui, shared/layout에 한 번만 만든다

## 서버 규칙

- Controller는 요청을 받고 응답만 돌려준다. 업무 규칙과 트랜잭션은 Service에 둔다
- 요청·응답 DTO는 Java record. 엔티티를 응답으로 바로 내보내지 않는다
- 엔티티에 setter를 두지 않고 approve(), reject()처럼 뜻이 있는 메서드로 상태를 바꾼다. 엔티티는 BaseTimeEntity를 상속한다
- 도메인 사이 호출은 서비스끼리만. 알림처럼 여러 곳에서 생기는 일은 ApplicationEventPublisher 이벤트로 보낸다
- 오류는 ErrorCode로만 던진다 (`throw new BusinessException(ErrorCode.XXX)`). 새 코드는 ErrorCode에 추가한다
- 상태 값은 varchar + `@Enumerated(EnumType.STRING)`

## DB 규칙

- 테이블은 Flyway만 만든다 (`ddl-auto: validate`). 엔티티는 기존 테이블에 맞춰 쓴다
- 이미 적용된 `V1__init_schema.sql`은 고치지 않는다. 바꿀 때는 `V2__설명.sql`처럼 새 파일을 추가한다
- 테이블·컬럼은 snake_case, 기본 키는 BIGINT IDENTITY, 시간은 timestamptz(UTC) → Java는 Instant
- 테이블 32개 (V1의 31개 + V4의 `employee_no_sequence`). 직원 테이블 이름은 `employee` (user 아님)

## API 공통 규칙

- 주소는 모두 `/api`로 시작, 복수 명사 + kebab-case. WebSocket은 `/ws`
- 성공은 데이터를 그대로, 오류는 `{ "code": "APPROVAL_NOT_FOUND", "message": "결재 문서를 찾을 수 없어요" }`
- 목록은 Pageable: `?page=0&size=20&sort=createdAt,desc`
- JSON 필드는 camelCase, 응답 시각은 UTC(`Z`). 화면에서 한국 시간으로 바꿔 보여 준다

## 인증 (만들 때 따를 설계)

- 그룹웨어 방식. 회원가입이 없다. 인사팀(ADMIN)이 사원번호와 초기 비밀번호로 계정을 만든다
- 사원번호는 서버가 정한다: E + 입사 연도 4자리 + 그 해 순번 4자리 (예: `E20270001`, 한 해 최대 9,999명). `POST /api/employees`는 사원번호를 받지 않고 응답의 `employeeNo`로 돌려준다
- 샘플 계정(비밀번호 `ondam1234!`): `E20200001`(ADMIN), `E20210002`(TEAM_LEAD), `E20240007`(MEMBER, 첫 로그인 상태)
- 로그인은 사원번호 + 비밀번호: `POST /api/auth/login` 본문 `{ employeeNo, password, rememberMe }`
- 새 계정은 `status`가 `INVITED`, `password_changed_at`이 `NULL`이다. `NULL`이면 첫 로그인 비밀번호 변경이 필요한 계정이다
- 로그인 응답에 `passwordChangeRequired`를 넣는다. `true`면 화면은 `/password-change`(Figma 25)로만 보낸다
- 비밀번호를 바꾸기 전에는 `PATCH /api/me/password`, `GET /api/me`, `/api/auth/refresh`, `/api/auth/logout` 말고 모든 API를 403 `AUTH_PASSWORD_CHANGE_REQUIRED`로 막는다. 바꾸면 `password_changed_at`을 채우고 `status`를 `ACTIVE`로 바꾼다
- 비밀번호를 잊으면 인사팀이 `POST /api/admin/accounts/{id}/password-reset`으로 초기 비밀번호를 다시 정하고 `password_changed_at`을 `NULL`로 되돌린다
- 초대 메일, 비밀번호 찾기 메일, `account_token`은 쓰지 않는다 (표는 V1에 있으니 그대로 둔다)
- Access Token(JWT, 30분)은 프론트 메모리(Zustand), Refresh Token(14일)은 HttpOnly 쿠키(SameSite=Strict, Path=/api/auth)
- 401이면 `/api/auth/refresh`를 한 번 호출 후 원래 요청 재시도. 앱 시작 시에도 refresh로 로그인 복원
- JWT 내용: sub(직원 ID), role(ADMIN·TEAM_LEAD·MEMBER), deptId, exp. 비밀키는 환경 변수 JWT_SECRET
- refresh_token 테이블에 해시로 저장, 갱신마다 교체. STATELESS, CSRF 끔
- 권한: `/api/admin/**`는 ADMIN, 메서드는 `@PreAuthorize`, 데이터별 검사(내 결재 차례인지 등)는 Service에서
- STOMP: CONNECT 헤더에 Bearer 토큰, ChannelInterceptor가 검사. `/app`(보내기), `/topic`(방 방송), `/user/queue`(개인)

## 개발 순서 (한 단계씩, 끝날 때마다 동작하는 상태로 커밋)

1. 프로젝트 세팅 — 완료 (/api/health)
2. 공통 UI 부품: Button, Input, Badge, Avatar, StatCard, EmptyState, Sidebar, TopBar, AppLayout — 완료
3. 인증: employee·department 엔티티, 사원번호 JWT 로그인·갱신·로그아웃, 01 로그인 화면, 25 첫 로그인 비밀번호 변경 화면, 라우트 가드, 역할별 샘플 계정 3개(V2 마이그레이션)
4. 인사 → 5. 공지 → 6. 전자결재 → 7. 근태·연차 → 8. 대시보드 → 9. 회의실 예약 → 10. 비품 → 11. 일정
12. 사내 메신저 → 13. 알림·검색·내 정보·권한 관리 → 14. 마무리(빈 화면·오류 화면, 배포, README)

## Git

- GitHub Flow: main + `feature/기능`, `fix/내용`, `chore/내용` 브랜치, PR 하나에 기능 하나, Squash merge
- 커밋 메시지: `타입(범위): 내용` (예: `feat(approval): 결재 상신 API 추가`). 타입은 feat, fix, refactor, test, docs, style, chore

## 테스트

- 서버: 규칙이 많은 Service는 JUnit 5 + Mockito, API는 MockMvc + Spring Security Test, 쿼리·DB 제약은 @DataJpaTest + Testcontainers
- 프론트: Vitest + React Testing Library로 로그인, 결재 작성 폼처럼 중요한 화면만
