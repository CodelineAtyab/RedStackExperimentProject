package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {
    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    private final CustomerService customerService;
    private final FeedbackService feedbackService;

    public CustomerController(CustomerService customerService, FeedbackService feedbackService) {
        this.customerService = customerService;
        this.feedbackService = feedbackService;
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerResponse> getOwnProfile(Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        String customerId = username != null ? SecurityConfig.USER_CUSTOMER_IDS.get(username) : null;

        if (customerId == null) {
            log.warn("GET /customers/profile - no customer mapping for user {}", username);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new CustomerResponse(null, null)
                            .setMessage("No customer profile mapped for user " + username));
        }

        Customer c = findCustomerOrNull(customerId);
        if (c == null) {
            log.warn("GET /customers/profile - customer {} not found for user {}", customerId, username);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(customerId, null)
                            .setMessage("Customer " + customerId + " not found"));
        }

        log.info("GET /customers/profile - loaded profile for customer {}", customerId);
        return ResponseEntity.ok(new CustomerResponse(c.getId(), c.getName())
                .setMessage("Customer profile"));
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<Customer> customers = customerService.getAllCustomers();
        log.info("GET /customers - returned {} customers", customers.size());
        List<CustomerResponse> result = new ArrayList<>();
        for (Customer c : customers) {
            result.add(new CustomerResponse(c.getId(), c.getName()).setMessage("Customer exists"));
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable String id) {
        Customer c = findCustomerOrNull(id);
        if (c == null) {
            log.warn("GET /customers/{} - customer not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(id, null).setMessage("Customer " + id + " not found"));
        }
        log.info("GET /customers/{} - returned customer", id);
        return ResponseEntity.ok(new CustomerResponse(c.getId(), c.getName()).setMessage("Customer exists"));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CustomerRequest req) {
        if (req == null || isBlank(req.name)) {
            log.warn("POST /customers - missing or blank customer name");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new CustomerResponse(null, req != null ? req.name : null).setMessage("name is required"));
        }

        Customer c = customerService.createCustomer(null, req.name);
        log.info("POST /customers - created customer {} ({})", c.getId(), c.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CustomerResponse(c.getId(), c.getName()).setMessage("Created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable String id, @RequestBody CustomerRequest req) {
        if (req == null || isBlank(req.name)) {
            log.warn("PUT /customers/{} - missing or blank customer name", id);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new CustomerResponse(id, null).setMessage("name is required"));
        }

        Customer existing = findCustomerOrNull(id);
        if (existing == null) {
            log.warn("PUT /customers/{} - customer not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(id, null).setMessage("Customer " + id + " not found"));
        }

        Customer c = customerService.updateCustomer(id, req.name);
        log.info("PUT /customers/{} - updated customer name to {}", id, c.getName());
        return ResponseEntity.ok(new CustomerResponse(c.getId(), c.getName()).setMessage("Updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {
        Customer existing = findCustomerOrNull(id);
        if (existing == null) {
            log.warn("DELETE /customers/{} - customer not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer " + id + " not found");
        }

        customerService.deleteCustomer(id);
        log.info("DELETE /customers/{} - deleted customer", id);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Customer " + id + " deleted");
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getFeedbackByCustomerId(@PathVariable String id) {
        Customer c = findCustomerOrNull(id);
        if (c == null) {
            log.warn("GET /customers/{}/feedback - customer not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(id, null).setMessage("Customer " + id + " not found"));
        }
        List<Feedback> items = feedbackService.getFeedbackByCustomerId(id);
        log.info("GET /customers/{}/feedback - returned {} feedbacks", id, items.size());
        return ResponseEntity.ok(items);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(@RequestParam String text) {
        List<Customer> matches = customerService.searchCustomers(text);
        log.info("GET /customers/search?text={} - returned {} customers", text, matches.size());
        if (matches.isEmpty()) {
            log.warn("Customer search for '{}' returned no results", text);
        }
        List<CustomerResponse> result = matches.stream()
                .map(c -> new CustomerResponse(c.getId(), c.getName()).setMessage("Customer exists"))
                .toList();
        return ResponseEntity.ok(result);
    }

    private Customer findCustomerOrNull(String id) {
        for (Customer c : customerService.getAllCustomers()) {
            if (id.equals(c.getId())) {
                return c;
            }
        }
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}