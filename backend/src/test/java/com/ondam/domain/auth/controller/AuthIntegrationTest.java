package com.ondam.domain.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * 로그인부터 토큰 갱신까지 실제 DB(Testcontainers)와 Spring Security 필터 체인을 모두 태워서 확인하는 테스트.
 * V2 seed 계정을 쓴다(번호는 V4에서 바뀐 새 형식): E20200001(ADMIN), E20210002(TEAM_LEAD, 비밀번호 바꾼 상태), E20240007(MEMBER, 첫 로그인 상태).
 * 테스트마다 트랜잭션을 롤백해서(@Transactional) 비밀번호 변경·토큰 교체 같은 상태 변화가 다른 테스트로 새지 않게 한다.
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@Import(AuthIntegrationTest.PingTestConfig.class)
@Transactional
class AuthIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    private static final String SEED_PASSWORD = "ondam1234!";

    @Test
    void 로그인에_성공하면_accessToken과_refresh_쿠키를_받는다() throws Exception {
        MvcResult result = mockMvc.perform(loginRequest("E20210002", SEED_PASSWORD, false))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.passwordChangeRequired").value(false))
                .andExpect(jsonPath("$.employee.employeeNo").value("E20210002"))
                .andReturn();

        Cookie cookie = result.getResponse().getCookie("refresh_token");
        assertThat(cookie).isNotNull();
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getPath()).isEqualTo("/api/auth");
        assertThat(cookie.getMaxAge()).isEqualTo(-1); // rememberMe=false → 세션 쿠키
    }

    @Test
    void rememberMe가_true면_14일짜리_쿠키를_받는다() throws Exception {
        MvcResult result = mockMvc.perform(loginRequest("E20210002", SEED_PASSWORD, true))
                .andExpect(status().isOk())
                .andReturn();

        Cookie cookie = result.getResponse().getCookie("refresh_token");
        assertThat(cookie.getMaxAge()).isEqualTo(14 * 24 * 60 * 60);
    }

    @Test
    void 비밀번호가_틀리면_401_AUTH_INVALID_CREDENTIALS() throws Exception {
        mockMvc.perform(loginRequest("E20210002", "wrong-password", false))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));
    }

    @Test
    void 토큰_없이_보호된_API를_부르면_401_AUTH_TOKEN_INVALID() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_TOKEN_INVALID"));
    }

    @Test
    void TEAM_LEAD이_관리자_API를_부르면_403_ACCESS_DENIED() throws Exception {
        String accessToken = login("E20210002", SEED_PASSWORD).get("accessToken").asText();

        mockMvc.perform(post("/api/admin/accounts/1/password-reset")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("newPassword", "Reset1234!"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    @Test
    void 첫_로그인_계정은_me와_password만_되고_나머지는_403_그리고_비밀번호를_바꾸면_풀린다() throws Exception {
        JsonNode loginBody = login("E20240007", SEED_PASSWORD);
        assertThat(loginBody.get("passwordChangeRequired").asBoolean()).isTrue();
        String accessToken = loginBody.get("accessToken").asText();
        String auth = "Bearer " + accessToken;

        // 1) 예외 목록이 아닌 API는 막힌다
        mockMvc.perform(get("/api/test/ping").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("AUTH_PASSWORD_CHANGE_REQUIRED"));

        // 2) GET /api/me는 예외라서 그대로 된다
        mockMvc.perform(get("/api/me").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeNo").value("E20240007"));

        // 3) 비밀번호를 바꾼다 (PATCH /api/me/password도 예외라서 이 토큰으로 호출할 수 있다)
        mockMvc.perform(patch("/api/me/password")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("currentPassword", SEED_PASSWORD, "newPassword", "NewPass1234!"))))
                .andExpect(status().isNoContent());

        // 4) 같은(예전) accessToken이어도 DB를 다시 봤기 때문에 이제는 막히지 않는다
        mockMvc.perform(get("/api/test/ping").header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk());

        // 5) 새 비밀번호로 다시 로그인하면 passwordChangeRequired가 false다
        JsonNode secondLogin = login("E20240007", "NewPass1234!");
        assertThat(secondLogin.get("passwordChangeRequired").asBoolean()).isFalse();
    }

    @Test
    void 인사팀이_비밀번호를_초기화하면_다시_첫_로그인_상태가_된다() throws Exception {
        // 먼저 본인이 비밀번호를 바꿔서 ACTIVE로 만들어 둔다
        JsonNode firstLogin = login("E20240007", SEED_PASSWORD);
        mockMvc.perform(patch("/api/me/password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + firstLogin.get("accessToken").asText())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("currentPassword", SEED_PASSWORD, "newPassword", "Changed1234!"))))
                .andExpect(status().isNoContent());
        JsonNode activeEmployee = login("E20240007", "Changed1234!").get("employee");
        long employeeId = activeEmployee.get("id").asLong();

        String adminToken = login("E20200001", SEED_PASSWORD).get("accessToken").asText();

        mockMvc.perform(post("/api/admin/accounts/" + employeeId + "/password-reset")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("newPassword", "Reset1234!"))))
                .andExpect(status().isNoContent());

        JsonNode afterReset = login("E20240007", "Reset1234!");
        assertThat(afterReset.get("passwordChangeRequired").asBoolean()).isTrue();
    }

    @Test
    void refresh는_토큰을_교체하고_예전_쿠키는_더_이상_못_쓴다() throws Exception {
        MvcResult loginResult = mockMvc.perform(loginRequest("E20210002", SEED_PASSWORD, true)).andReturn();
        Cookie oldCookie = loginResult.getResponse().getCookie("refresh_token");

        MvcResult refreshResult = mockMvc.perform(post("/api/auth/refresh").cookie(oldCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        Cookie newCookie = refreshResult.getResponse().getCookie("refresh_token");

        assertThat(newCookie.getValue()).isNotEqualTo(oldCookie.getValue());

        // 예전 쿠키는 더 이상 안 된다 (교체됐으므로)
        mockMvc.perform(post("/api/auth/refresh").cookie(oldCookie))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_TOKEN_INVALID"));

        // 새 쿠키는 된다
        mockMvc.perform(post("/api/auth/refresh").cookie(newCookie)).andExpect(status().isOk());
    }

    @Test
    void 로그아웃하면_refresh_쿠키가_무효화된다() throws Exception {
        MvcResult loginResult = mockMvc.perform(loginRequest("E20210002", SEED_PASSWORD, false)).andReturn();
        Cookie cookie = loginResult.getResponse().getCookie("refresh_token");

        mockMvc.perform(post("/api/auth/logout").cookie(cookie)).andExpect(status().isNoContent());

        mockMvc.perform(post("/api/auth/refresh").cookie(cookie))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_TOKEN_INVALID"));
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder loginRequest(
            String employeeNo, String password, boolean rememberMe) throws Exception {
        return post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        Map.of("employeeNo", employeeNo, "password", password, "rememberMe", rememberMe)));
    }

    private JsonNode login(String employeeNo, String password) throws Exception {
        MvcResult result = mockMvc.perform(loginRequest(employeeNo, password, false))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    /** PasswordChangeRequiredFilter가 "예외 목록이 아닌 모든 API"를 막는지 확인하기 위한 테스트 전용 엔드포인트. */
    @TestConfiguration
    static class PingTestConfig {
        @Bean
        PingController pingController() {
            return new PingController();
        }
    }

    @RestController
    static class PingController {
        @GetMapping("/api/test/ping")
        public Map<String, String> ping() {
            return Map.of("pong", "ok");
        }
    }
}
