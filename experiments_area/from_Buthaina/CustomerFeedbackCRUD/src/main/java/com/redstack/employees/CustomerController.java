package com.redstack.employees;

import com.redstack.employees.service.CustomerUserStore;
import org.springframework.security.core.Authentication;
import com.redstack.employees.dto.CustomerRequest;
import com.redstack.employees.dto.CustomerResponse;
import com.redstack.employees.service.CustomerService;
import com.redstack.employees.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.UUID;
import java.util.Map;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private CustomerUserStore customerUserStore;

    // 1. Create customer
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody CustomerRequest request) {

        if (request.getName() == null ||
                request.getName().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(new CustomerResponse(null, null)
                            .setMessage("Customer name is required"));
        }

        Customer customer = new Customer();

        customer.setId(UUID.randomUUID().toString());
        customer.setName(request.getName());

        Customer created = customerService.addCustomer(customer);

        CustomerResponse response =
                new CustomerResponse(created.getId(), created.getName())
                        .setMessage("Created");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Get all customers
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllCustomers() {

        return ResponseEntity.ok(
                customerService.getAllCustomers());
    }

    // 3. Get customer by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(id, null)
                            .setMessage("Customer not found"));
        }

        CustomerResponse response =
                new CustomerResponse(customer.getId(), customer.getName())
                        .setMessage("Customer exists");

        return ResponseEntity.ok(response);
    }

    // 4. Update customer
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCustomer(
            @PathVariable String id,
            @RequestBody Customer updatedCustomer) {

        if (updatedCustomer.getName() == null ||
                updatedCustomer.getName().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Customer name is required"));
        }

        Customer customer =
                customerService.updateCustomer(id, updatedCustomer);

        if (customer == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Customer not found"));
        }

        return ResponseEntity.ok(customer);
    }

    // 5. Delete customer
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCustomer(
            @PathVariable String id) {

        if (!customerService.deleteCustomer(id)) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Customer not found"));
        }

        feedbackService.deleteCustomerFeedback(id);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("message", "Customer deleted successfully"));
    }

    // 6. Get feedback belonging to a customer
    @GetMapping("/{id}/feedback")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER', 'CUSTOMER')")
    public ResponseEntity<?> getCustomerFeedback(
            @PathVariable String id,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_CUSTOMER"))) {

            String ownId =
                    customerUserStore.getCustomerId(authentication.getName());

            if (!id.equals(ownId)) {

                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Access denied"));
            }
        }

        if (customerService.getCustomerById(id) == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Customer not found"));
        }

        return ResponseEntity.ok(
                feedbackService.getCustomerFeedback(id));
    }

    // 7. Get customer profile
    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getProfile(
            Authentication authentication) {

        String username = authentication.getName();

        String customerId =
                customerUserStore.getCustomerId(username);

        if (customerId == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Customer profile not found"));
        }

        return ResponseEntity.ok(
                Map.of("customerId", customerId));
    }
}