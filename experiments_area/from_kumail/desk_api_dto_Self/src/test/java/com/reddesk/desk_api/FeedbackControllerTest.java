package com.reddesk.desk_api;

import com.reddesk.desk_api.Controller.CustomerController;
import com.reddesk.desk_api.Controller.FeedbackController;
import com.reddesk.desk_api.enums.FeedbackType;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FeedbackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CustomerController.listOfCustomers.clear();
        FeedbackController.listOfFeedback.clear();
        CustomerController.listOfCustomers.add(new Customer("c1", "Alice"));
        FeedbackController.listOfFeedback.add(new Feedback("f1", "Great service!", FeedbackType.PRAISE, "c1"));
    }

    @Test
    void getFeedbacksWithoutCredentialsReturns401() throws Exception {
        mockMvc.perform(get("/feedbacks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getFeedbacksWhenAuthenticatedReturns200WithEnumType() throws Exception {
        mockMvc.perform(get("/feedbacks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("PRAISE"))
                .andExpect(jsonPath("$[0].message").value("Great service!"));
    }

    @Test
    @WithMockUser
    void postFeedbackWithValidEnumReturns201() throws Exception {
        mockMvc.perform(post("/feedbacks")
                        .with(csrf())
                        .header("X-Customer-Id", "c1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Add dark mode\",\"type\":\"SUGGESTION\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("SUGGESTION"))
                .andExpect(jsonPath("$.messageType").value("success"));
    }

    @Test
    @WithMockUser
    void postFeedbackWithInvalidEnumReturns400WithClearMessage() throws Exception {
        mockMvc.perform(post("/feedbacks")
                        .with(csrf())
                        .header("X-Customer-Id", "c1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"x\",\"type\":\"banana\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messageType").value("error"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @WithMockUser
    void postFeedbackWithoutCsrfReturns403ByDefault() throws Exception {
        mockMvc.perform(post("/feedbacks")
                        .header("X-Customer-Id", "c1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"No CSRF token\",\"type\":\"COMPLAIN\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void deleteFeedbackWhenAuthenticatedReturns202() throws Exception {
        mockMvc.perform(delete("/feedbacks/f1").with(csrf()))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value("Feedback f1 deleted"));
    }
}
