package org.example;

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
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new CustomerResponse(null, null)
                            .setMessage("No customer profile mapped for user " + username));
        }

        Customer c = findCustomerOrNull(customerId);
        if (c == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(customerId, null)
                            .setMessage("Customer " + customerId + " not found"));
        }

        return ResponseEntity.ok(new CustomerResponse(c.getId(), c.getName())
                .setMessage("Customer profile"));
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> result = new ArrayList<>();
        for (Customer c : customerService.getAllCustomers()) {
            result.add(new CustomerResponse(c.getId(), c.getName()).setMessage("Customer exists"));
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable String id) {
        Customer c = findCustomerOrNull(id);
        if (c == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(id, null).setMessage("Customer " + id + " not found"));
        }
        return ResponseEntity.ok(new CustomerResponse(c.getId(), c.getName()).setMessage("Customer exists"));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CustomerRequest req) {
        if (req == null || isBlank(req.id)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new CustomerResponse(null, req != null ? req.name : null).setMessage("id is required"));
        }
        if (isBlank(req.name)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new CustomerResponse(req.id, null).setMessage("name is required"));
        }

        Customer c = customerService.createCustomer(req.id, req.name);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CustomerResponse(c.getId(), c.getName()).setMessage("Created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable String id, @RequestBody CustomerRequest req) {
        if (req == null || isBlank(req.name)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new CustomerResponse(id, null).setMessage("name is required"));
        }

        Customer existing = findCustomerOrNull(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(id, null).setMessage("Customer " + id + " not found"));
        }

        Customer c = customerService.updateCustomer(id, req.name);
        return ResponseEntity.ok(new CustomerResponse(c.getId(), c.getName()).setMessage("Updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {
        Customer existing = findCustomerOrNull(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer " + id + " not found");
        }

        customerService.deleteCustomer(id);
        List<Feedback> allFeedback = feedbackService.getAllFeedbacks();
        for (int i = allFeedback.size() - 1; i >= 0; i--) {
            if (id.equals(allFeedback.get(i).getCustomerId())) {
                allFeedback.remove(i);
            }
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Customer " + id + " deleted");
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getFeedbackByCustomerId(@PathVariable String id) {
        Customer c = findCustomerOrNull(id);
        if (c == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(id, null).setMessage("Customer " + id + " not found"));
        }
        return ResponseEntity.ok(feedbackService.getFeedbackByCustomerId(id));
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