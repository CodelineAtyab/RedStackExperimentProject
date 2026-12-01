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
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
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
    void getFeedbacksWithWrongPasswordReturns401() throws Exception {
        mockMvc.perform(get("/feedbacks")
                        .with(httpBasic("admin", "wrongpassword")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getFeedbacksAsCustomerReturns200() throws Exception {
        mockMvc.perform(get("/feedbacks")
                        .with(httpBasic("customer", "customer123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("PRAISE"))
                .andExpect(jsonPath("$[0].message").value("Great service!"));
    }

    @Test
    void getFeedbacksAsAdminReturns200() throws Exception {
        mockMvc.perform(get("/feedbacks")
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("PRAISE"));
    }

    @Test
    void postFeedbackAsCustomerReturns201() throws Exception {
        mockMvc.perform(post("/feedbacks")
                        .with(httpBasic("customer", "customer123"))
                        .header("X-Customer-Id", "c1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Add dark mode\",\"type\":\"SUGGESTION\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("SUGGESTION"))
                .andExpect(jsonPath("$.messageType").value("success"));
    }

    @Test
    void postFeedbackAsAdminReturns201() throws Exception {
        mockMvc.perform(post("/feedbacks")
                        .with(httpBasic("admin", "admin123"))
                        .header("X-Customer-Id", "c1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Admin note\",\"type\":\"PRAISE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("PRAISE"))
                .andExpect(jsonPath("$.messageType").value("success"));
    }

    @Test
    void postFeedbackWithInvalidEnumReturns400WithClearMessage() throws Exception {
        mockMvc.perform(post("/feedbacks")
                        .with(httpBasic("customer", "customer123"))
                        .header("X-Customer-Id", "c1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"x\",\"type\":\"banana\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messageType").value("error"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void deleteFeedbackAsCustomerReturns403() throws Exception {
        mockMvc.perform(delete("/feedbacks/f1")
                        .with(httpBasic("customer", "customer123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteFeedbackWithoutCredentialsReturns401() throws Exception {
        mockMvc.perform(delete("/feedbacks/f1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteFeedbackAsAdminReturns202() throws Exception {
        mockMvc.perform(delete("/feedbacks/f1")
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value("Feedback f1 deleted"));
    }
}
