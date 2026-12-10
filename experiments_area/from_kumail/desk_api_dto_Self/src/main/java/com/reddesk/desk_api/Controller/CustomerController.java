package com.reddesk.desk_api.Controller;

import com.reddesk.desk_api.dto.CustomerRequest;
import com.reddesk.desk_api.dto.CustomerResponse;
import com.reddesk.desk_api.dto.FeedbackResponse;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import com.reddesk.desk_api.security.InMemoryUserStore;
import com.reddesk.desk_api.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping(path = "/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    private final CustomerService customerService;
    private final InMemoryUserStore userStore;

    public CustomerController(CustomerService customerService, InMemoryUserStore userStore) {
        this.customerService = customerService;
        this.userStore = userStore;
    }

    @GetMapping(path = "/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerResponse> getProfile(Authentication authentication) {
        String username = authentication.getName();
        Optional<String> customerIdOpt = userStore.findCustomerIdByUsername(username);

        if (customerIdOpt.isEmpty()) {
            CustomerResponse response = new CustomerResponse(
                    null,
                    "No customer ID associated with user " + username,
                    "error"
            );
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        String customerId = customerIdOpt.get();
        Optional<Customer> customerOpt = customerService.getCustomerById(customerId);
        if (customerOpt.isPresent()) {
            return ResponseEntity.ok(toResponse(customerOpt.get(), "Customer profile found"));
        }

        CustomerResponse response = new CustomerResponse(
                null,
                "Customer " + customerId + " not found",
                "error"
        ).setCustomerId(customerId);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> responses = customerService.getAllCustomers().stream()
                .map(c -> toResponse(c, "Customer found"))
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping(path = "/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(@RequestParam String text) {
        List<CustomerResponse> responses = customerService.searchCustomersByName(text).stream()
                .map(c -> toResponse(c, "Customer found"))
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(@PathVariable String id) {
        Optional<Customer> customerOpt = customerService.getCustomerById(id);
        if (customerOpt.isPresent()) {
            return ResponseEntity.ok(toResponse(customerOpt.get(), "Customer found"));
        }

        CustomerResponse response = new CustomerResponse(
                null,
                "Customer not found",
                "error"
        ).setCustomerId(id);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(
            @RequestBody(required = false) CustomerRequest request) {

        if (request == null || request.name == null || request.name.isBlank()) {
            CustomerResponse response = new CustomerResponse(
                    request == null ? null : request.name,
                    "Customer name is required",
                    "error"
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Customer customer = customerService.createCustomer(request.name);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(customer, "Customer created"));
    }

    @PutMapping(path = "/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody(required = false) CustomerRequest request) {

        if (request == null || request.name == null || request.name.isBlank()) {
            CustomerResponse response = new CustomerResponse(
                    request == null ? null : request.name,
                    "Customer name is required",
                    "error"
            ).setCustomerId(id);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Optional<Customer> updatedOpt = customerService.updateCustomer(id, request.name);
        if (updatedOpt.isEmpty()) {
            CustomerResponse response = new CustomerResponse(
                    null,
                    "Customer " + id + " not found",
                    "error"
            ).setCustomerId(id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        return ResponseEntity.ok(toResponse(updatedOpt.get(), "Customer updated"));
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {
        if (!customerService.deleteCustomer(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Customer not found"));
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("message", "Customer " + id + " and their feedback deleted"));
    }

    @GetMapping(path = "/{id}/feedback")
    public ResponseEntity<?> getCustomerFeedback(@PathVariable String id) {
        if (customerService.getCustomerById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Customer " + id + " not found"));
        }

        List<FeedbackResponse> responses = customerService.getCustomerFeedback(id).stream()
                .map(this::toFeedbackResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    private CustomerResponse toResponse(Customer customer, String message) {
        return new CustomerResponse(customer.name, message, "success")
                .setCustomerId(customer.id);
    }

    private FeedbackResponse toFeedbackResponse(Feedback feedback) {
        String customerId = feedback.customer != null ? feedback.customer.id : null;
        return new FeedbackResponse(feedback.message, customerId, "success")
                .setFeedbackId(feedback.id)
                .setType(feedback.type);
    }
}
