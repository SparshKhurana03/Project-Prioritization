package com.portal.prioritisation.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "portal.seed-data=false")
@AutoConfigureMockMvc
class ProjectApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    private String validBody() {
        return """
                {
                  "requesterName": "Asha Singh",
                  "businessUnit": "MOTOR",
                  "department": "Manufacturing Excellence",
                  "requiredFor": "PLANT_OT",
                  "requestType": "AUTOMATION",
                  "requirementsSummary": "Automate daily production-loss consolidation.",
                  "requiredBy": "%s",
                  "sponsorType": "DEPARTMENT_HOD",
                  "sponsorName": "Plant HOD",
                  "benefits": ["TIME_SAVING"]
                }
                """.formatted(LocalDate.now().plusMonths(2));
    }

    private static String basic(String username, String password) {
        String encoded = Base64.getEncoder()
                .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }

    private String createDraft() throws Exception {
        String response = mvc.perform(post("/api/projects")
                        .header("Authorization", basic("requester", "requester123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn().getResponse().getContentAsString();
        JsonNode node = json.readTree(response);
        return node.get("id").asText();
    }

    @Test
    void createdDraftCanBeFetched() throws Exception {
        String id = createDraft();
        mvc.perform(get("/api/projects/{id}", id)
                        .header("Authorization", basic("requester", "requester123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.submittedAt").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void invalidCreateReturns400WithAllViolations() throws Exception {
        mvc.perform(post("/api/projects")
                        .header("Authorization", basic("requester", "requester123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations", hasSize(org.hamcrest.Matchers.greaterThan(5))));
    }

    @Test
    void invalidTransitionReturns409WithContext() throws Exception {
        String id = createDraft();
        mvc.perform(post("/api/projects/{id}/start-review", id)
                        .header("Authorization", basic("evaluator", "evaluator123")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.currentStatus").value("DRAFT"))
                .andExpect(jsonPath("$.operation").value("startReview"));
    }

    @Test
    void submitSetsStatusAndTimestamp() throws Exception {
        String id = createDraft();
        mvc.perform(post("/api/projects/{id}/submit", id)
                        .header("Authorization", basic("requester", "requester123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.submittedAt").exists());
    }

    @Test
    void unknownProjectReturns404() throws Exception {
        mvc.perform(get("/api/projects/{id}", "00000000-0000-0000-0000-000000000000")
                        .header("Authorization", basic("requester", "requester123")))
                .andExpect(status().isNotFound());
    }
}
