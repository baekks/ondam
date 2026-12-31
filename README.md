# Ondam (온담) 그룹웨어

포트폴리오용 사내 그룹웨어. 저장소 하나에 프론트(`frontend/`)와 서버(`backend/`)가 들어 있어요.

| 영역 | 기술 |
| --- | --- |
| 프론트 | React 19, TypeScript, Vite 8, CSS Modules + `tokens.css` |
| 서버 | Spring Boot 3.5, Spring Data JPA, Flyway |
| DB | PostgreSQL 16 |

## 준비물

- JDK 17 이상 (`java -version`으로 확인)
- Node.js 20.19 이상 또는 22.12 이상 (`node -v`)
- PostgreSQL 16: 아래 두 방법 중 **하나만** 쓰면 돼요.

## 1. DB 띄우기

**방법 A. Docker Desktop이 있으면** (접속 정보: `localhost:5433`, DB·계정·비밀번호 모두 `ondam`)

```bash
docker compose up -d      # 끌 때는 docker compose down
```

호스트 포트를 5433으로 뒀어요. 맥에 PostgreSQL을 따로 설치해서 5432를 이미 쓰고 있는 경우가 많아서예요.

**방법 B. Homebrew로 직접 설치** (접속 정보: `localhost:5432`, DB·계정·비밀번호 모두 `ondam`)

```bash
brew install postgresql@16
brew services start postgresql@16
psql postgres -c "CREATE ROLE ondam LOGIN PASSWORD 'ondam';" -c "CREATE DATABASE ondam OWNER ondam;"
```

`psql`을 못 찾으면 `brew info postgresql@16`이 알려 주는 PATH 줄을 `~/.zshrc`에 넣어 주세요.

## 2. 서버 실행 (8080)

```bash
cd backend
./gradlew bootRun
```

처음 실행하면 Flyway가 `src/main/resources/db/migration/V1__init_schema.sql`을 적용해서 테이블 31개를 만들어요.
로그에 `Successfully applied 1 migration`이 보이면 된 거예요. 확인: http://localhost:8080/api/health

IntelliJ에서는 `backend` 폴더를 열고 `OndamApplication`을 실행해도 돼요.

## 3. 화면 실행 (5173)

```bash
cd frontend
npm install
npm run dev
```

http://localhost:5173 에서 "API UP · DB UP"이 보이면 프론트, 서버, DB가 모두 연결된 거예요.
`/api`, `/ws` 요청은 Vite 프록시가 8080으로 넘겨요.

## 샘플 계정

비밀번호는 모두 `ondam1234!`예요. 로컬 개발·시연용이에요.

| 사원번호 | 역할 | 상태 |
| --- | --- | --- |
| `E20200001` | ADMIN | 바로 로그인 |
| `E20210002` | TEAM_LEAD | 바로 로그인 |
| `E20240007` | MEMBER | 첫 로그인 (비밀번호를 바꿔야 해요) |

사원번호는 직원을 추가할 때 서버가 정해요: E + 입사 연도 4자리 + 그 해 순번 4자리 (예: `E20270001`).

## 자주 쓰는 명령

| 명령 | 하는 일 |
| --- | --- |
| `./gradlew test` (backend) | 서버 테스트 (DB 없이 돌아감) |
| `npm run build` (frontend) | 타입 검사와 빌드 |
| `npm run lint` / `npm run format` (frontend) | 린트(oxlint) / Prettier 정리 |

## DB를 처음부터 다시 만들고 싶을 때

V1 SQL을 고쳤다면 이미 적용된 DB와 맞지 않아 서버가 안 떠요. 개발 중에는 DB를 비우고 다시 실행하면 돼요.

- 방법 A: `docker compose down -v` 후 `docker compose up -d`
- 방법 B: `psql postgres -c "DROP DATABASE ondam;" -c "CREATE DATABASE ondam OWNER ondam;"`

테이블을 바꿀 때는 원래 V1을 고치지 않고 `V2__설명.sql`처럼 새 파일을 추가하는 게 Flyway 규칙이에요.

## 폴더 구조

```
ondam/
├─ frontend/src/
│  ├─ app/          App.tsx (지금은 연결 확인 화면)
│  ├─ styles/       tokens.css (Figma 그대로), global.css
│  ├─ shared/api/   client.ts (서버 호출 공통)
│  └─ features/     메뉴별 폴더가 들어갈 자리
├─ backend/src/main/java/com/ondam/
│  ├─ global/       config, security, error(공통 오류 형식), common, health
│  └─ domain/       메뉴별 패키지가 들어갈 자리
├─ docker-compose.yml
└─ .env.example     배포 때 쓸 환경 변수 목록
```

로그인(Spring Security, JWT), 라우터·상태 관리 라이브러리는 각 단계를 만들 때 추가해요.
