package com.example.PractisingReadingRequest.controller;

import com.example.PractisingReadingRequest.dto.CustomerRequest;
import com.example.PractisingReadingRequest.dto.CustomerResponse;
import com.example.PractisingReadingRequest.model.Customer;
import com.example.PractisingReadingRequest.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> result = new ArrayList<>();
        for (Customer c : customerService.findAll()) {
            result.add(new CustomerResponse(c.getId(), c.getName()).setMessage("Customer exists"));
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(@PathVariable String id) {
        Customer customer = customerService.findById(id);
        if (customer == null) {
            return error(HttpStatus.NOT_FOUND, id, "customer " + id + " not found");
        }
        CustomerResponse response = new CustomerResponse(customer.getId(), customer.getName())
                .setMessage("Customer exists");
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(@RequestBody CustomerRequest request) {
        if (request.name == null || request.name.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, null, "name is required");
        }
        Customer saved = customerService.create(request.name);
        CustomerResponse response = new CustomerResponse(saved.getId(), saved.getName())
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable String id,
                                                           @RequestBody CustomerRequest request) {
        if (request.name == null || request.name.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, id, "name is required");
        }
        Customer updated = customerService.update(id, request.name);
        if (updated == null) {
            return error(HttpStatus.NOT_FOUND, id, "customer " + id + " not found");
        }
        CustomerResponse response = new CustomerResponse(updated.getId(), updated.getName())
                .setMessage("Updated");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {
        boolean deleted = customerService.delete(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("customer " + id + " not found");
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("customer " + id + " deleted");
    }

    @DeleteMapping
    public ResponseEntity<String> deleteAllCustomers() {
        customerService.deleteAll();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("all customers deleted");
    }

    private ResponseEntity<CustomerResponse> error(HttpStatus status, String id, String message) {
        return ResponseEntity.status(status).body(new CustomerResponse(id, null).setMessage(message));
    }
}