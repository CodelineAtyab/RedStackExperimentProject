package com.redstack.feedbackcrudcustomerlink.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.redstack.feedbackcrudcustomerlink.config.SecurityConfig;
import com.redstack.feedbackcrudcustomerlink.model.Customer;
import com.redstack.feedbackcrudcustomerlink.service.CustomerService;

@WebMvcTest(CustomerController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "ADMIN")
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @Test
    @DisplayName("GET /customers/search?text=sal returns 200 and the matching customers")
    void searchCustomers_returnsOk() throws Exception {
        Customer salma = new Customer("Salma");
        salma.id = "c1";
        when(customerService.searchCustomersByName("sal")).thenReturn(List.of(salma));

        mockMvc.perform(get("/customers/search").param("text", "sal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Salma"));
    }

    @Test
    @DisplayName("GET /customers/search returns 200 with [] when nothing matches")
    void searchCustomers_noMatches_returnsEmptyList() throws Exception {
        when(customerService.searchCustomersByName("zzz")).thenReturn(List.of());

        mockMvc.perform(get("/customers/search").param("text", "zzz"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    @DisplayName("GET /customers/search without text returns 400")
    void searchCustomers_missingText_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/customers/search")).andExpect(status().isBadRequest());

        verifyNoInteractions(customerService);
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    @DisplayName("GET /customers/search as CUSTOMER returns 403")
    void searchCustomers_asCustomer_returnsForbidden() throws Exception {
        mockMvc.perform(get("/customers/search").param("text", "sal")).andExpect(status().isForbidden());

        verifyNoInteractions(customerService);
    }
}
