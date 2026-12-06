package com.Employees.EmpAPI.Controller;

import com.Employees.EmpAPI.DTO.CustomerRequest;
import com.Employees.EmpAPI.DTO.CustomerResponse;
import com.Employees.EmpAPI.DTO.FeedbackResponse;
import com.Employees.EmpAPI.Models.Customer;
import com.Employees.EmpAPI.Models.Feedback;
import com.Employees.EmpAPI.Service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {
    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    private final CustomerService customers;

    public CustomerController(CustomerService customers) {
        this.customers = customers;
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(customers.findAll().stream().map(this::toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSpecific(@PathVariable String id) {
        Customer customer = customers.findById(id);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Customer not found"));
        }
        return ResponseEntity.ok(toResponse(customer));
    }

    @PostMapping
    public ResponseEntity<?> registerCustomer(@RequestBody CustomerRequest request) {
        if (request.name == null || request.name.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Validation failed", "errors", Map.of("name", "Customer name is required and cannot be blank.")));
        }
        Customer customer = customers.create(request.name, request.id);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "That customer profile is already linked."));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(customer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody CustomerRequest request) {
        if (request.name == null || request.name.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Validation failed", "errors", Map.of("name", "Customer name is required and cannot be blank.")));
        }
        Customer customer = customers.update(id, request.name);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Cannot update. Customer with ID " + id + " not found."));
        }
        return ResponseEntity.ok(toResponse(customer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        if (!customers.delete(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Cannot delete. Customer with ID " + id + " not found."));
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getallfeedback(@PathVariable String id) {
        List<Feedback> entries = customers.findFeedback(id);
        if (entries == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Customer with ID " + id + " not found."));
        }
        return ResponseEntity.ok(entries.stream().map(this::toFeedbackResponse).toList());
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        String profileKey = customers.findProfileKey(authentication.getName());
        if (profileKey == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "No customer profile is linked to this account."));
        }
        Customer customer = customers.findByProfileKey(profileKey);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Your customer profile was not found."));
        }
        return ResponseEntity.ok(toResponse(customer));
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.id, customer.name);
    }

    private FeedbackResponse toFeedbackResponse(Feedback entry) {
        return new FeedbackResponse(entry.getId(), entry.getCustomerId(), entry.getMessage(), entry.getType());
    }
    @GetMapping("/name/{name}")
    public ResponseEntity<List<CustomerResponse>> getAllCustomersbyName(@PathVariable String name) {
        List<Customer> entry = customers.searchByName(name);
        if (entry.isEmpty()) {
            log.warn("Customer name search returned {} results", entry.size());
        } else {
            log.info("Customer name search returned {} results", entry.size());
        }
        return ResponseEntity.ok(entry.stream().map(this::toResponse).toList());
    }

}
