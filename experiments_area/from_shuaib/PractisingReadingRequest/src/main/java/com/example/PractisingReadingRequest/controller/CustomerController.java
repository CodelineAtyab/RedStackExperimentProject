package com.example.PractisingReadingRequest.controller;

import com.example.PractisingReadingRequest.dto.CustomerRequest;
import com.example.PractisingReadingRequest.dto.CustomerResponse;
import com.example.PractisingReadingRequest.model.Customer;
import com.example.PractisingReadingRequest.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> result = toResponses(customerService.findAll());
        log.info("GET /customers - returned {} customers", result.size());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(@RequestParam String text) {
        List<CustomerResponse> result = toResponses(customerService.searchByName(text));
        if (result.isEmpty()) {
            log.warn("GET /customers/search - no customer name contains '{}'", text);
        } else {
            log.info("Found {} customers whose name contains '{}'", result.size(), text);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(@PathVariable String id) {
        Customer customer = customerService.findById(id);
        if (customer == null) {
            log.warn("GET /customers/{} - customer not found", id);
            return error(HttpStatus.NOT_FOUND, id, "customer " + id + " not found");
        }
        return ResponseEntity.ok(
                new CustomerResponse(customer.getId(), customer.getName()).setMessage("Customer exists"));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(@RequestBody CustomerRequest request) {
        if (request.name == null || request.name.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, null, "name is required");
        }
        Customer saved = customerService.create(request.name);
        log.info("POST /customers - created customer {}", saved.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CustomerResponse(saved.getId(), saved.getName()).setMessage("Created"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable String id,
                                                           @RequestBody CustomerRequest request) {
        if (request.name == null || request.name.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, id, "name is required");
        }
        Customer updated = customerService.update(id, request.name);
        if (updated == null) {
            log.warn("PATCH /customers/{} - customer not found", id);
            return error(HttpStatus.NOT_FOUND, id, "customer " + id + " not found");
        }
        return ResponseEntity.ok(
                new CustomerResponse(updated.getId(), updated.getName()).setMessage("Updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {
        boolean deleted = customerService.delete(id);
        if (!deleted) {
            log.warn("DELETE /customers/{} - customer not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("customer " + id + " not found");
        }
        log.info("DELETE /customers/{} - deleted", id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("customer " + id + " deleted");
    }

    @DeleteMapping
    public ResponseEntity<String> deleteAllCustomers() {
        customerService.deleteAll();
        log.info("DELETE /customers - all customers deleted");
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("all customers deleted");
    }

    private List<CustomerResponse> toResponses(List<Customer> customers) {
        List<CustomerResponse> result = new ArrayList<>();
        for (Customer c : customers) {
            result.add(new CustomerResponse(c.getId(), c.getName()).setMessage("Customer exists"));
        }
        return result;
    }

    private ResponseEntity<CustomerResponse> error(HttpStatus status, String id, String message) {
        return ResponseEntity.status(status).body(new CustomerResponse(id, null).setMessage(message));
    }
}