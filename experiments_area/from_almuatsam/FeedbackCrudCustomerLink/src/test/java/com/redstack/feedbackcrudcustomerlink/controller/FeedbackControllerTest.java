package com.redstack.feedbackcrudcustomerlink.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.redstack.feedbackcrudcustomerlink.model.Customer;
import com.redstack.feedbackcrudcustomerlink.store.InMemoryDataStore;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "CUSTOMER")
class FeedbackControllerTest {

    private static final String CUSTOMER_ID = "c1";

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        InMemoryDataStore.customers.clear();
        InMemoryDataStore.feedbackList.clear();
        Customer customer = new Customer();
        customer.id = CUSTOMER_ID;
        customer.name = "Alice";
        InMemoryDataStore.customers.add(customer);
    }

    private String body(String typeJson) {
        String typePart = typeJson == null ? "" : ",\"type\":" + typeJson;
        return "{\"message\":\"Nice\",\"customerId\":\"" + CUSTOMER_ID + "\"" + typePart + "}";
    }

    @Test
    @DisplayName("POST /feedback with valid type returns 201 and the type")
    void createFeedback_validType_returnsCreated() throws Exception {
        mockMvc.perform(post("/feedback").contentType(MediaType.APPLICATION_JSON).content(body("\"PRAISE\"")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("PRAISE"))
                .andExpect(jsonPath("$.messageType").value("Feedback created"));
    }

    @ParameterizedTest(name = "POST /feedback with type {0} returns 400")
    @ValueSource(strings = { "\"BOGUS\"", "\"praise\"", "\"\"", "1", "null" })
    void createFeedback_invalidType_returnsBadRequest(String typeJson) throws Exception {
        mockMvc.perform(post("/feedback").contentType(MediaType.APPLICATION_JSON).content(body(typeJson)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /feedback without type returns 400")
    void createFeedback_missingType_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/feedback").contentType(MediaType.APPLICATION_JSON).content(body(null)))
                .andExpect(status().isBadRequest());
    }
}
