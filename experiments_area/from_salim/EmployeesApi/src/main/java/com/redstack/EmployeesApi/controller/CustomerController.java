package com.redstack.EmployeesApi.controller;

import com.redstack.EmployeesApi.dto.CustomerRequest;
import com.redstack.EmployeesApi.dto.CustomerResponse;
import com.redstack.EmployeesApi.model.Customer;
import com.redstack.EmployeesApi.service.CustomerService;
import com.redstack.EmployeesApi.service.FeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {
    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomer(@PathVariable String id) {
        Optional<Customer> customer = customerService.getCustomerById(id);

        if (customer.isEmpty()) {
            CustomerResponse response = new CustomerResponse(id, null).setMessage("Customer " + id + " not found", "ERROR");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Customer foundCustomer = customer.get();

        CustomerResponse response = new CustomerResponse(foundCustomer.getId(), foundCustomer.getName()).setMessage("Customer exists", "INFO");

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<?> createCustomer(
            @RequestBody CustomerRequest request) {

        if (request == null || request.name == null || request.name.isBlank()) {
            return badRequest("Customer name is required");
        }

        Customer customer = new Customer(request.name);
        Customer createdCustomer = customerService.createCustomer(customer);

        CustomerResponse response =
                new CustomerResponse(createdCustomer.getId(), createdCustomer.getName()).setMessage("Customer created", "INFO");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable String id,
            @RequestBody Customer replacement) {

        if (replacement == null || replacement.getName() == null || replacement.getName().isBlank()) {
            return badRequest("Customer name is required");
        }

        Optional<Customer> existing = customerService.getCustomerById(id);

        if (existing.isEmpty()) {
            return customerNotFound(id);
        }

        Optional<Customer> updated =
                customerService.updateCustomer(id, replacement);

        return ResponseEntity.ok(updated.orElseThrow());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {
        Optional<Customer> existing = customerService.getCustomerById(id);

        if (existing.isEmpty()) {
            return customerNotFound(id);
        }

        feedbackService.deleteFeedbackForCustomer(id);
        customerService.deleteCustomer(id);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("message", "Customer " + id + " and their feedback deleted"));
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getCustomerFeedback(@PathVariable String id) {
        if (customerService.getCustomerById(id).isEmpty()) {
            return customerNotFound(id);
        }

        return ResponseEntity.ok(feedbackService.getFeedbackForCustomer(id));
    }

    private ResponseEntity<Map<String, String>> customerNotFound(String id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Customer " + id + " not found"));
    }

    private ResponseEntity<Map<String, String>> badRequest(String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", message));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Customer>> searchCustomers(@RequestParam String text) {
        List<Customer> results = customerService.searchByName(text);

        if (results.isEmpty()) {
            log.warn("No customers found matching {}", text);
        } else {
            log.info("Found {} customers matching {}", results.size(), text);
        }

        return ResponseEntity.ok(results);
    }
}