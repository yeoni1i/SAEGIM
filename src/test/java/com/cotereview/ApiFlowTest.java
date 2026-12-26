package com.cotereview;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** 로그인부터 등록, 복습, 다음 복습일 계산까지 실제 서버와 DB로 확인한다. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test;MODE=MySQL",
        "app.vapid.key-file=build/test-vapid.properties"})
@AutoConfigureMockMvc
@ActiveProfiles("local")
class ApiFlowTest {

    @Autowired MockMvc mvc;

    @Test
    void 어제_푼_문제를_등록하면_오늘_복습할_수_있다() throws Exception {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        MockHttpSession session = login("a@example.com");
        String card = """
                {"url":"https://www.acmicpc.net/problem/1753","title":"최단경로",
                 "solvedOn":"%s","solveMethod":"HINT"}""".formatted(today.minusDays(1));

        mvc.perform(json(post("/api/cards"), card).session(session)).andExpect(status().isCreated());
        mvc.perform(json(post("/api/cards"), card).session(session)).andExpect(status().isConflict());

        String list = mvc.perform(get("/api/reviews/today").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cards.length()").value(1))
                .andExpect(jsonPath("$.cards[0].stage").value(1))
                .andReturn().getResponse().getContentAsString();
        int id = com.jayway.jsonpath.JsonPath.read(list, "$.cards[0].id");

        // 다른 사용자는 볼 수도, 기록할 수도 없다.
        MockHttpSession other = login("b@example.com");
        mvc.perform(get("/api/cards/" + id).session(other)).andExpect(status().isNotFound());

        String solved = "{\"result\":\"SOLVED\"}";
        mvc.perform(json(post("/api/cards/" + id + "/reviews"), solved).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stage").value(2))
                .andExpect(jsonPath("$.nextReviewOn").value(today.plusDays(2).toString()));
        mvc.perform(json(post("/api/cards/" + id + "/reviews"), solved).session(session))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/cards").param("q", "최단").param("site", "BOJ").session(session))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(delete("/api/me").with(csrf()).session(session)).andExpect(status().isNoContent());
    }

    @Test
    void 로그인하지_않으면_막는다() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    private MockHttpSession login(String email) throws Exception {
        return (MockHttpSession) mvc.perform(json(post("/api/auth/local-login"), "{\"email\":\"" + email + "\"}"))
                .andExpect(status().isNoContent()).andReturn().getRequest().getSession();
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder json(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request, String body) {
        return request.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
