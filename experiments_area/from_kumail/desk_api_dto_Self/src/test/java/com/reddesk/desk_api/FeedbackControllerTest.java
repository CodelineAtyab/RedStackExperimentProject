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

import java.nio.file.Files;
import java.nio.file.Path;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
        CustomerController.listOfCustomers.add(new Customer("C001", "Customer One"));
        CustomerController.listOfCustomers.add(new Customer("C002", "Customer Two"));
        FeedbackController.listOfFeedback.add(new Feedback("f1", "Great service!", FeedbackType.PRAISE, "C001"));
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
    void getFeedbacksAsCustomerReturns403() throws Exception {
        mockMvc.perform(get("/feedbacks")
                        .with(httpBasic("customer1", "customer123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void getFeedbacksAsMaintainerReturns200() throws Exception {
        mockMvc.perform(get("/feedbacks")
                        .with(httpBasic("maintainer", "maintainer123")))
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
                        .with(httpBasic("customer1", "customer123"))
                        .header("X-Customer-Id", "C001")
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
                        .header("X-Customer-Id", "C001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Admin note\",\"type\":\"PRAISE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("PRAISE"))
                .andExpect(jsonPath("$.messageType").value("success"));
    }

    @Test
    void postFeedbackAsMaintainerReturns403() throws Exception {
        mockMvc.perform(post("/feedbacks")
                        .with(httpBasic("maintainer", "maintainer123"))
                        .header("X-Customer-Id", "C001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Maintainer note\",\"type\":\"PRAISE\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void postFeedbackWithInvalidEnumReturns400WithClearMessage() throws Exception {
        mockMvc.perform(post("/feedbacks")
                        .with(httpBasic("customer1", "customer123"))
                        .header("X-Customer-Id", "C001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"x\",\"type\":\"banana\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messageType").value("error"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void deleteFeedbackAsCustomerReturns403() throws Exception {
        mockMvc.perform(delete("/feedbacks/f1")
                        .with(httpBasic("customer1", "customer123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteFeedbackAsMaintainerReturns403() throws Exception {
        mockMvc.perform(delete("/feedbacks/f1")
                        .with(httpBasic("maintainer", "maintainer123")))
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

    @Test
    void customerEndpointsAdminAllowedAndCustomerMaintainerForbidden() throws Exception {
        mockMvc.perform(get("/customers")
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/customers/C001")
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value("C001"));

        mockMvc.perform(post("/customers")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New Customer\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/customers/C001")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated One\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/customers/C002")
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isAccepted());

        mockMvc.perform(get("/customers")
                        .with(httpBasic("customer1", "customer123")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/customers/C001")
                        .with(httpBasic("maintainer", "maintainer123")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/customers")
                        .with(httpBasic("customer1", "customer123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Blocked\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/customers/C001")
                        .with(httpBasic("maintainer", "maintainer123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Blocked\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/customers/C001")
                        .with(httpBasic("customer1", "customer123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void profileReturnsOwnCustomerForCustomer1AndCustomer2And403ForAdminAndMaintainer() throws Exception {
        mockMvc.perform(get("/customers/profile")
                        .with(httpBasic("customer1", "customer123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value("C001"))
                .andExpect(jsonPath("$.name").value("Customer One"));

        mockMvc.perform(get("/customers/profile")
                        .with(httpBasic("customer2", "customer456")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value("C002"))
                .andExpect(jsonPath("$.name").value("Customer Two"));

        mockMvc.perform(get("/customers/profile")
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/customers/profile")
                        .with(httpBasic("maintainer", "maintainer123")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/customers/profile"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void swaggerDocsAndOpenApiJsonArePublicAndIncludeBasicAuth() throws Exception {
        mockMvc.perform(get("/docs"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());

        String openApiJson = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/feedbacks']").exists())
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Files.writeString(Path.of("openapi.json"), openApiJson);
    }
}
