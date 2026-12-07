package com.noor.employeesapi.controller;

import com.noor.employeesapi.dto.CustomerRequest;
import com.noor.employeesapi.dto.CustomerResponse;
import com.noor.employeesapi.model.Customer;
import com.noor.employeesapi.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse()
                .setId(customer.getId())
                .setName(customer.getName())
                .setEmail(customer.getEmail());
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {

        Map<String, String> customerIds = new HashMap<>();
        customerIds.put("customer1", "C001");
        customerIds.put("customer2", "C002");

        String username = authentication.getName();
        String customerId = customerIds.get(username);

        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No customer profile assigned");
        }

        Customer customer = customerService.getCustomerById(customerId);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        return ResponseEntity.ok(toResponse(customer));
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(
                customerService.getAllCustomers()
                        .stream()
                        .map(this::toResponse)
                        .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(
            @PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        return ResponseEntity.ok(toResponse(customer));
    }

    @PostMapping
    public ResponseEntity<?> addCustomer(
            @RequestBody CustomerRequest request) {

        if (request.getName() == null || request.getName().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Name and email are required");
        }

        Customer customer = new Customer(
                UUID.randomUUID().toString(),
                request.getName(),
                request.getEmail()
        );

        if (customerService.addCustomer(customer)) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(toResponse(customer));
        }

        return ResponseEntity.badRequest()
                .body("Customer already exists");
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable String id,
            @RequestBody CustomerRequest request) {

        if (request.getName() == null || request.getName().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Name and email are required");
        }

        Customer updatedCustomer = new Customer(
                id,
                request.getName(),
                request.getEmail()
        );

        Customer customer = customerService.updateCustomer(
                id, updatedCustomer
        );

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        return ResponseEntity.ok(toResponse(customer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {

        if (customerService.deleteCustomer(id)) {
            return ResponseEntity.accepted()
                    .body("Customer deleted successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Customer not found");
    }
}