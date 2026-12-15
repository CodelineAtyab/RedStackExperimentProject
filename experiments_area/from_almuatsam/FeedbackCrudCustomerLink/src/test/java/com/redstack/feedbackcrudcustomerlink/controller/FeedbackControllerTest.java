package com.redstack.feedbackcrudcustomerlink.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.redstack.feedbackcrudcustomerlink.config.SecurityConfig;
import com.redstack.feedbackcrudcustomerlink.model.Customer;
import com.redstack.feedbackcrudcustomerlink.model.Feedback;
import com.redstack.feedbackcrudcustomerlink.model.FeedbackType;
import com.redstack.feedbackcrudcustomerlink.service.FeedbackService;

@WebMvcTest(FeedbackController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "CUSTOMER")
class FeedbackControllerTest {

    private static final String CUSTOMER_ID = "c1";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FeedbackService feedbackService;

    private String body(String typeJson) {
        String typePart = typeJson == null ? "" : ",\"type\":" + typeJson;
        return "{\"message\":\"Nice\",\"customerId\":\"" + CUSTOMER_ID + "\"" + typePart + "}";
    }

    private Feedback savedFeedback(String id, FeedbackType type) {
        Customer customer = new Customer("Alice");
        customer.id = CUSTOMER_ID;
        Feedback feedback = new Feedback("Nice", customer, type);
        feedback.id = id;
        return feedback;
    }

    @Test
    @DisplayName("POST /feedback with a valid type returns 201 and the response body")
    void createFeedback_validType_returnsCreated() throws Exception {
        when(feedbackService.createFeedback(any(Feedback.class), eq(CUSTOMER_ID)))
                .thenReturn(savedFeedback("f1", FeedbackType.PRAISE));

        mockMvc.perform(post("/feedback").contentType(MediaType.APPLICATION_JSON).content(body("\"PRAISE\"")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("f1"))
                .andExpect(jsonPath("$.customerId").value(CUSTOMER_ID))
                .andExpect(jsonPath("$.type").value("PRAISE"))
                .andExpect(jsonPath("$.messageType").value("Feedback created"));
    }

    @ParameterizedTest(name = "POST /feedback with type {0} returns 400")
    @ValueSource(strings = { "\"BOGUS\"", "\"praise\"", "\"\"", "null" })
    void createFeedback_invalidType_returnsBadRequest(String typeJson) throws Exception {
        mockMvc.perform(post("/feedback").contentType(MediaType.APPLICATION_JSON).content(body(typeJson)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(feedbackService);
    }

    @Test
    @DisplayName("POST /feedback without a type returns 400")
    void createFeedback_missingType_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/feedback").contentType(MediaType.APPLICATION_JSON).content(body(null)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(feedbackService);
    }

    @Test
    @DisplayName("POST /feedback for an unknown customer returns 400")
    void createFeedback_unknownCustomer_returnsBadRequest() throws Exception {
        when(feedbackService.createFeedback(any(Feedback.class), eq(CUSTOMER_ID))).thenReturn(null);

        mockMvc.perform(post("/feedback").contentType(MediaType.APPLICATION_JSON).content(body("\"PRAISE\"")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithAnonymousUser
    @DisplayName("POST /feedback without credentials returns 401")
    void createFeedback_anonymous_returnsUnauthorized() throws Exception {
        mockMvc.perform(post("/feedback").contentType(MediaType.APPLICATION_JSON).content(body("\"PRAISE\"")))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(feedbackService);
    }

    @Test
    @DisplayName("GET /feedback as CUSTOMER returns 403")
    void getAllFeedback_asCustomer_returnsForbidden() throws Exception {
        mockMvc.perform(get("/feedback")).andExpect(status().isForbidden());

        verifyNoInteractions(feedbackService);
    }

    @Test
    @WithMockUser(roles = "MAINTAINER")
    @DisplayName("GET /feedback as MAINTAINER returns 200 and the list")
    void getAllFeedback_asMaintainer_returnsOk() throws Exception {
        when(feedbackService.getAllFeedback()).thenReturn(List.of(savedFeedback("f1", FeedbackType.PRAISE)));

        mockMvc.perform(get("/feedback"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("f1"))
                .andExpect(jsonPath("$[0].type").value("PRAISE"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PUT /feedback/{id} as ADMIN returns 200 and the updated body")
    void updateFeedback_asAdmin_returnsOk() throws Exception {
        when(feedbackService.getFeedbackById("f1"))
                .thenReturn(Optional.of(savedFeedback("f1", FeedbackType.PRAISE)));
        when(feedbackService.updateFeedback(eq("f1"), any(Feedback.class), eq(CUSTOMER_ID)))
                .thenReturn(Optional.of(savedFeedback("f1", FeedbackType.COMPLAIN)));

        mockMvc.perform(put("/feedback/f1").contentType(MediaType.APPLICATION_JSON).content(body("\"COMPLAIN\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("COMPLAIN"))
                .andExpect(jsonPath("$.messageType").value("Feedback updated"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PUT /feedback/{id} for an unknown id returns 404")
    void updateFeedback_unknownId_returnsNotFound() throws Exception {
        when(feedbackService.getFeedbackById("missing")).thenReturn(Optional.empty());

        mockMvc.perform(put("/feedback/missing").contentType(MediaType.APPLICATION_JSON)
                .content(body("\"PRAISE\"")))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PUT /feedback/{id} for an unknown customer returns 400")
    void updateFeedback_unknownCustomer_returnsBadRequest() throws Exception {
        when(feedbackService.getFeedbackById("f1"))
                .thenReturn(Optional.of(savedFeedback("f1", FeedbackType.PRAISE)));
        when(feedbackService.updateFeedback(eq("f1"), any(Feedback.class), eq(CUSTOMER_ID)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/feedback/f1").contentType(MediaType.APPLICATION_JSON).content(body("\"PRAISE\"")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /feedback/{id} as CUSTOMER returns 403")
    void updateFeedback_asCustomer_returnsForbidden() throws Exception {
        mockMvc.perform(put("/feedback/f1").contentType(MediaType.APPLICATION_JSON).content(body("\"PRAISE\"")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(feedbackService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DELETE /feedback/{id} as ADMIN returns 200 with a confirmation")
    void deleteFeedback_asAdmin_returnsOk() throws Exception {
        when(feedbackService.deleteFeedback("f1")).thenReturn(true);

        mockMvc.perform(delete("/feedback/f1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Feedback deleted: id=f1"));
        verify(feedbackService).deleteFeedback("f1");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DELETE /feedback/{id} for an unknown id returns 404")
    void deleteFeedback_unknownId_returnsNotFound() throws Exception {
        when(feedbackService.deleteFeedback("missing")).thenReturn(false);

        mockMvc.perform(delete("/feedback/missing")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /feedback/{id} as CUSTOMER returns 403")
    void deleteFeedback_asCustomer_returnsForbidden() throws Exception {
        mockMvc.perform(delete("/feedback/f1")).andExpect(status().isForbidden());

        verifyNoInteractions(feedbackService);
    }

    @Test
    @WithMockUser(roles = "MAINTAINER")
    @DisplayName("GET /feedbacks/type/COMPLAIN returns 200 and the list")
    void getFeedbackByType_validType_returnsOk() throws Exception {
        when(feedbackService.getFeedbackByType(FeedbackType.COMPLAIN))
                .thenReturn(List.of(savedFeedback("f1", FeedbackType.COMPLAIN)));

        mockMvc.perform(get("/feedbacks/type/COMPLAIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("COMPLAIN"));
    }

    @Test
    @WithMockUser(roles = "MAINTAINER")
    @DisplayName("GET /feedbacks/type/{type} is case-insensitive and returns 200 with [] when nothing matches")
    void getFeedbackByType_noMatches_returnsEmptyList() throws Exception {
        when(feedbackService.getFeedbackByType(FeedbackType.PRAISE)).thenReturn(List.of());

        mockMvc.perform(get("/feedbacks/type/praise"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    @WithMockUser(roles = "MAINTAINER")
    @DisplayName("GET /feedbacks/type/BOGUS returns 400")
    void getFeedbackByType_invalidType_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/feedbacks/type/BOGUS")).andExpect(status().isBadRequest());

        verifyNoInteractions(feedbackService);
    }

    @Test
    @DisplayName("GET /feedbacks/type/COMPLAIN as CUSTOMER returns 403")
    void getFeedbackByType_asCustomer_returnsForbidden() throws Exception {
        mockMvc.perform(get("/feedbacks/type/COMPLAIN")).andExpect(status().isForbidden());

        verifyNoInteractions(feedbackService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /feedbacks/customer?name=Alice returns 200 and the list")
    void getFeedbackByCustomerName_returnsOk() throws Exception {
        when(feedbackService.getFeedbackByCustomerName("Alice"))
                .thenReturn(List.of(savedFeedback("f1", FeedbackType.PRAISE)));

        mockMvc.perform(get("/feedbacks/customer").param("name", "Alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("f1"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /feedbacks/customer without a name returns 400")
    void getFeedbackByCustomerName_missingName_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/feedbacks/customer")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/feedbacks/customer").param("name", "  ")).andExpect(status().isBadRequest());

        verifyNoInteractions(feedbackService);
    }
}
