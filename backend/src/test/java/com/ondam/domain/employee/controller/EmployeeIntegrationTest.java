package com.ondam.domain.employee.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ondam.domain.employee.entity.Employee;
import com.ondam.domain.employee.entity.EmployeeStatus;
import com.ondam.domain.employee.repository.EmployeeRepository;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** 인사 API를 실제 DB(Testcontainers)와 보안 필터까지 태워 확인한다. V2·V3 샘플 계정을 쓰고 테스트마다 롤백한다. */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@Transactional
class EmployeeIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    private static final String SEED_PASSWORD = "ondam1234!";
    private static final String ADMIN = "E20200001";
    private static final String TEAM_LEAD = "E20210002";
    private static final String MEMBER = "E20240002";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    EmployeeRepository employeeRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void ADMIN이_직원을_추가하면_INVITED_계정과_입사_이력이_생긴다() throws Exception {
        send(post("/api/employees"), ADMIN, newEmployee())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeNo").value("E20270001"))
                .andExpect(jsonPath("$.email").value("seoyeon.park@ondam.test"))
                .andExpect(jsonPath("$.status").value("INVITED"))
                .andExpect(jsonPath("$.personnelHistory", hasSize(1)))
                .andExpect(jsonPath("$.personnelHistory[0].type").value("HIRE"))
                .andExpect(jsonPath("$.personnelHistory[0].content").value("개발팀 배치 · 사원"))
                .andExpect(jsonPath("$.personnelHistory[0].effectiveDate").value("2027-01-04"))
                .andExpect(jsonPath("$.leaveBalances", hasSize(0)))
                .andExpect(jsonPath("$.assets", hasSize(0)));

        Employee saved = employeeRepository.findByEmployeeNo("E20270001").orElseThrow();
        assertThat(saved.getStatus()).isEqualTo(EmployeeStatus.INVITED);
        assertThat(saved.getPasswordChangedAt()).isNull();
        assertThat(saved.getPasswordHash()).isNotEqualTo("Ondam2027!");
    }

    @Test
    void 새로_추가한_계정으로_로그인하면_passwordChangeRequired가_true다() throws Exception {
        send(post("/api/employees"), ADMIN, newEmployee()).andExpect(status().isCreated());

        assertThat(login("E20270001", "Ondam2027!").get("passwordChangeRequired").asBoolean()).isTrue();
    }

    @Test
    void 같은_해에_두_명을_추가하면_순번이_1_늘어난다() throws Exception {
        expectCreatedNo(newEmployee("first@ondam.test", "2027-01-04"), "E20270001");
        expectCreatedNo(newEmployee("second@ondam.test", "2027-12-31"), "E20270002");
    }

    @Test
    void 연도가_다르면_각자_0001부터_매긴다() throws Exception {
        expectCreatedNo(newEmployee("a@ondam.test", "2027-01-04"), "E20270001");
        expectCreatedNo(newEmployee("b@ondam.test", "2028-01-03"), "E20280001");
        expectCreatedNo(newEmployee("c@ondam.test", "2027-02-01"), "E20270002");
    }

    @Test
    void 직원이_이미_있는_해는_마지막_순번_다음부터_매긴다() throws Exception {
        expectCreatedNo(newEmployee("next@ondam.test", "2024-12-02"), "E20240008");
    }

    @Test
    void 요청에_사원번호를_넣어도_무시한다() throws Exception {
        Map<String, Object> body = newEmployee();
        body.put("employeeNo", "E20279999");

        expectCreatedNo(body, "E20270001");
    }

    @Test
    void 한_해_순번은_9999까지만_쓰고_넘으면_409() throws Exception {
        jdbcTemplate.update("INSERT INTO employee_no_sequence (year, last_seq) VALUES (2027, 9998)");

        expectCreatedNo(newEmployee("last@ondam.test", "2027-01-04"), "E20279999");
        send(post("/api/employees"), ADMIN, newEmployee("over@ondam.test", "2027-01-04"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMPLOYEE_NO_EXHAUSTED"));
    }

    @Test
    void 기존_샘플_번호가_새_형식으로_바뀌고_연도별_마지막_순번이_채워진다() {
        assertThat(jdbcTemplate.queryForList("SELECT employee_no FROM employee ORDER BY employee_no", String.class))
                .containsExactly(
                        "E20180001", "E20190004", "E20200001", "E20200010", "E20210002", "E20210005", "E20220003",
                        "E20220008", "E20230002", "E20240002", "E20240007", "E20250003", "E20260001");
        assertThat(jdbcTemplate.queryForList(
                        "SELECT year || ':' || last_seq FROM employee_no_sequence ORDER BY year", String.class))
                .containsExactly(
                        "2018:1", "2019:4", "2020:10", "2021:5", "2022:8", "2023:2", "2024:7", "2025:3", "2026:1");
    }

    @Test
    void 이메일이_대소문자만_달라도_409() throws Exception {
        Map<String, Object> body = newEmployee();
        body.put("email", "Jiwon.Kim@ondam.test");

        send(post("/api/employees"), ADMIN, body)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_DUPLICATED"));
    }

    @Test
    void ADMIN이_아니면_추가와_수정이_403() throws Exception {
        for (String employeeNo : new String[] {MEMBER, TEAM_LEAD}) {
            send(post("/api/employees"), employeeNo, newEmployee())
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
            send(patch("/api/employees/" + idOf(MEMBER)), employeeNo, Map.of("name", "바뀐이름"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
        }
        assertThat(employeeRepository.findByEmployeeNo("E20270001")).isEmpty();
    }

    @Test
    void 초기_비밀번호가_규칙에_안_맞으면_400() throws Exception {
        Map<String, Object> body = newEmployee();
        body.put("initialPassword", "short");

        send(post("/api/employees"), ADMIN, body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void 부서와_직급을_바꾸면_이력이_남고_같은_값이면_안_남는다() throws Exception {
        String url = "/api/employees/" + idOf("E20250003");
        Map<String, Object> change = Map.of("deptId", deptIdOf(MEMBER), "position", "선임");

        send(patch(url), ADMIN, change)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deptName").value("개발팀"))
                .andExpect(jsonPath("$.phone").value("010-0000-3003"))
                .andExpect(jsonPath("$.personnelHistory[*].type", contains("PROMOTION", "DEPT_MOVE", "HIRE")))
                .andExpect(jsonPath("$.personnelHistory[0].content").value("사원 → 선임"))
                .andExpect(jsonPath("$.personnelHistory[1].content").value("디자인팀 → 개발팀"));

        send(patch(url), ADMIN, change)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.personnelHistory", hasSize(3)));
    }

    @Test
    void 빈_글자는_지우고_직속_상사는_removeManager로_지운다() throws Exception {
        send(patch("/api/employees/" + idOf(MEMBER)), ADMIN, Map.of("phone", "", "removeManager", true))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").isEmpty())
                .andExpect(jsonPath("$.manager").isEmpty())
                .andExpect(jsonPath("$.extension").value("4203"));
    }

    @Test
    void 아래_직원을_직속_상사로_정하면_400() throws Exception {
        send(patch("/api/employees/" + idOf(TEAM_LEAD)), ADMIN, Map.of("managerId", idOf(MEMBER)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void 목록은_부서와_이름과_사원번호로_찾고_페이지로_나눈다() throws Exception {
        String token = token(MEMBER);

        getAs(token, "/api/employees?size=8&page=1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(13))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content", hasSize(5)));
        getAs(token, "/api/employees?keyword=김지원")
                .andExpect(jsonPath("$.content[*].employeeNo", contains(MEMBER)));
        getAs(token, "/api/employees?keyword=e2024&status=ACTIVE")
                .andExpect(jsonPath("$.content[*].employeeNo", contains(MEMBER)));
        getAs(token, "/api/employees?deptId=" + deptIdOf(MEMBER))
                .andExpect(jsonPath("$.totalElements").value(5));
        // LIKE 특수 문자는 글자 그대로 찾는다. (get에 값으로 넘겨야 %가 제대로 인코딩된다)
        mockMvc.perform(get("/api/employees").param("keyword", "%")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void 잘못된_상태나_정렬_칸은_400_없는_직원은_404() throws Exception {
        String token = token(MEMBER);

        getAs(token, "/api/employees?status=WHAT").andExpect(status().isBadRequest());
        getAs(token, "/api/employees?sort=what").andExpect(status().isBadRequest());
        getAs(token, "/api/employees/999999")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EMPLOYEE_NOT_FOUND"));
    }

    @Test
    void 퇴사자는_인원_수와_기본_목록에서_빠진다() throws Exception {
        String token = token(MEMBER);
        // 퇴사 처리 기능은 아직 없어서 상태를 직접 바꿔 둔다.
        Employee resigned = employeeRepository.findByEmployeeNo("E20260001").orElseThrow();
        org.springframework.test.util.ReflectionTestUtils.setField(resigned, "status", EmployeeStatus.RESIGNED);
        employeeRepository.saveAndFlush(resigned);

        getAs(token, "/api/employees").andExpect(jsonPath("$.totalElements").value(12));
        getAs(token, "/api/employees?status=RESIGNED").andExpect(jsonPath("$.totalElements").value(1));
        getAs(token, "/api/departments")
                .andExpect(jsonPath("$[*].name", contains("인사팀", "개발팀", "디자인팀")))
                .andExpect(jsonPath("$[*].employeeCount", contains(4, 4, 4)));
        getAs(token, "/api/employees/stats/by-department")
                .andExpect(jsonPath("$.totalCount").value(12))
                .andExpect(jsonPath("$.activeCount").value(11))
                .andExpect(jsonPath("$.invitedCount").value(1))
                .andExpect(jsonPath("$.departments", hasSize(3)));
    }

    private void expectCreatedNo(Map<String, Object> body, String employeeNo) throws Exception {
        send(post("/api/employees"), ADMIN, body)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeNo").value(employeeNo));
    }

    private Map<String, Object> newEmployee(String email, String hireDate) {
        Map<String, Object> body = newEmployee();
        body.put("email", email);
        body.put("hireDate", hireDate);
        return body;
    }

    private Map<String, Object> newEmployee() {
        Map<String, Object> body = new HashMap<>();
        body.put("name", "박서연");
        body.put("email", "Seoyeon.Park@ondam.test");
        body.put("deptId", deptIdOf(MEMBER));
        body.put("position", "사원");
        body.put("role", "MEMBER");
        body.put("employmentType", "REGULAR");
        body.put("hireDate", "2027-01-04");
        body.put("initialPassword", "Ondam2027!");
        return body;
    }

    private Long idOf(String employeeNo) {
        return employeeRepository.findByEmployeeNo(employeeNo).orElseThrow().getId();
    }

    private Long deptIdOf(String employeeNo) {
        return employeeRepository.findByEmployeeNo(employeeNo).orElseThrow().getDepartment().getId();
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String employeeNo, Map<String, Object> body)
            throws Exception {
        return mockMvc.perform(request
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(employeeNo))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private ResultActions getAs(String token, String url) throws Exception {
        return mockMvc.perform(get(url).header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private String token(String employeeNo) throws Exception {
        return login(employeeNo, SEED_PASSWORD).get("accessToken").asText();
    }

    private JsonNode login(String employeeNo, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("employeeNo", employeeNo, "password", password, "rememberMe", false))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response);
    }
}
