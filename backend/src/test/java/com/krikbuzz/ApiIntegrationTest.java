package com.krikbuzz;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK, properties = {
    "spring.datasource.url=jdbc:h2:mem:krikbuzz-test;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "app.jwt.secret=test-secret-key-that-is-long-enough-for-hmac-sha-256",
    "app.simulator.enabled=false",
    "app.admin.email=admin@test.local",
    "app.admin.password=test-password-123"
})
@AutoConfigureMockMvc
class ApiIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    @Test
    void healthAndSeededDemoMatchArePublic() throws Exception {
        mvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ok"));
        mvc.perform(get("/api/matches"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("demo"))
            .andExpect(jsonPath("$[0].team1").value("India"))
            .andExpect(jsonPath("$[0].team2").value("Australia"));
    }

    @Test
    void signupReturnsJwtAndPasswordsAreNeverIncluded() throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"fan@example.test","password":"password123","name":"Rahul"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andExpect(jsonPath("$.user.name").value("Rahul"))
            .andExpect(jsonPath("$.user.role").value("FAN"))
            .andReturn();
        JsonNode response = mapper.readTree(result.getResponse().getContentAsString());
        org.junit.jupiter.api.Assertions.assertFalse(response.path("user").has("password"));
    }

    @Test
    void simulationRejectsAnonymousAndFansButAllowsAdmin() throws Exception {
        mvc.perform(post("/api/matches/demo/simulate")).andExpect(status().isUnauthorized());
        String fanToken = tokenFor("fan2@example.test", "password123", "Fan Two");
        mvc.perform(post("/api/matches/demo/simulate").header("Authorization", "Bearer " + fanToken))
            .andExpect(status().isForbidden());
        String adminToken = login("admin@test.local", "test-password-123");
        mvc.perform(post("/api/matches/demo/simulate").header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.seq").isNumber());
    }

    @Test
    void ballHistoryReplaysDeliveriesAfterSequence() throws Exception {
        String adminToken = login("admin@test.local", "test-password-123");
        mvc.perform(post("/api/matches/demo/simulate").header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk());
        mvc.perform(get("/api/matches/demo/balls").param("since", "0"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.balls.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
            .andExpect(jsonPath("$.balls[0].seq").isNumber());
    }

    @Test
    void aPredictionForAnOverThatHasStartedIsLocked() throws Exception {
        String adminToken = login("admin@test.local", "test-password-123");
        mvc.perform(post("/api/matches/demo/simulate").header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk());
        String fanToken = tokenFor("locked-" + java.util.UUID.randomUUID() + "@example.test",
            "password123", "Locked Fan");
        MvcResult matchResult = mvc.perform(get("/api/matches")).andExpect(status().isOk()).andReturn();
        JsonNode match = mapper.readTree(matchResult.getResponse().getContentAsString()).get(0);
        String lockedPrediction = mapper.writeValueAsString(java.util.Map.of(
            "innings", match.path("currentInnings").asInt(),
            "over", match.path("predictionOver").asInt() - 1,
            "bucket", "0-5"));
        mvc.perform(post("/api/matches/demo/predictions").header("Authorization", "Bearer " + fanToken)
                .contentType(MediaType.APPLICATION_JSON).content(lockedPrediction))
            .andExpect(status().isConflict());
    }

    @Test
    void unknownMatchQuestionReturnsRequiredNoDataAnswer() throws Exception {
        mvc.perform(post("/api/matches/demo/ask").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"question":"What is the weather on Mars?"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.answer").value("I don't have enough match data to answer that question."));
    }

    @Test
    void predictionIsStoredOnceAndDuplicateSubmissionsConflict() throws Exception {
        String email = "prediction-" + java.util.UUID.randomUUID() + "@example.test";
        String token = tokenFor(email, "password123", "Prediction Fan");
        MvcResult matchResult = mvc.perform(get("/api/matches")).andExpect(status().isOk()).andReturn();
        JsonNode match = mapper.readTree(matchResult.getResponse().getContentAsString()).get(0);
        String body = mapper.writeValueAsString(java.util.Map.of(
            "innings", match.path("currentInnings").asInt(),
            "over", match.path("predictionOver").asInt(),
            "bucket", "6-10"));
        mvc.perform(post("/api/matches/demo/predictions").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.bucket").value("6-10"));
        mvc.perform(post("/api/matches/demo/predictions").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isConflict());
    }

    @Test
    void chatModeratesAbuseAndEnforcesFiveMessageWindow() throws Exception {
        String abusiveToken = tokenFor("abuse-" + java.util.UUID.randomUUID() + "@example.test",
            "password123", "Safe Fan");
        mvc.perform(post("/api/matches/demo/chat").header("Authorization", "Bearer " + abusiveToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"text":"kill yourself"}
                    """))
            .andExpect(status().isUnprocessableEntity());

        String chatToken = tokenFor("chat-" + java.util.UUID.randomUUID() + "@example.test",
            "password123", "Chat Fan");
        for (int index = 0; index < 5; index++) {
            mvc.perform(post("/api/matches/demo/chat").header("Authorization", "Bearer " + chatToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(java.util.Map.of("text", "Great delivery " + index))))
                .andExpect(status().isOk());
        }
        mvc.perform(post("/api/matches/demo/chat").header("Authorization", "Bearer " + chatToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"text":"One more message"}
                    """))
            .andExpect(status().isTooManyRequests());
    }

    private String tokenFor(String email, String password, String name) throws Exception {
        mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(java.util.Map.of("email", email, "password", password, "name", name))))
            .andExpect(status().isOk());
        return login(email, password);
    }

    private String login(String email, String password) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(java.util.Map.of("email", email, "password", password))))
            .andExpect(status().isOk()).andReturn();
        return mapper.readTree(result.getResponse().getContentAsString()).path("token").asText();
    }
}
