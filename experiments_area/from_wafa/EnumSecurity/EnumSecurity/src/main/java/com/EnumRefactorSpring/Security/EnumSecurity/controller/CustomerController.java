package com.EnumRefactorSpring.Security.EnumSecurity.controller;

import com.EnumRefactorSpring.Security.EnumSecurity.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.EnumRefactorSpring.Security.EnumSecurity.dto.CustomerRequest;
import com.EnumRefactorSpring.Security.EnumSecurity.dto.CustomerResponse;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        return ResponseEntity.status(HttpStatus.OK)
                .body(customerService.getAllCustomers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable String id) {

        CustomerResponse response = customerService.getCustomer(id);

        if (response == null) {

            CustomerResponse error = new CustomerResponse(null)
                    .setCustomerId(id)
                    .setMessage("Customer " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(error);
        }

        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody(required = false) CustomerRequest request) {

        if (request == null || request.name == null
                || request.name.isBlank()) {

            CustomerResponse response = new CustomerResponse(null)
                    .setMessage("Name is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.addCustomer(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody(required = false) CustomerRequest request) {

        if (request == null || request.name == null
                || request.name.isBlank()) {

            CustomerResponse response = new CustomerResponse(null)
                    .setCustomerId(id)
                    .setMessage("Name is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        if (!customerService.customerExists(id)) {

            CustomerResponse response = new CustomerResponse(null)
                    .setCustomerId(id)
                    .setMessage("Customer " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        return ResponseEntity.status(HttpStatus.OK)
                .body(customerService.updateCustomer(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CustomerResponse> deleteCustomer(
            @PathVariable String id) {

        if (!customerService.customerExists(id)) {

            CustomerResponse response = new CustomerResponse(null)
                    .setCustomerId(id)
                    .setMessage("Customer " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(customerService.deleteCustomer(id));
    }

    @DeleteMapping
    public ResponseEntity<CustomerResponse> deleteAllCustomers() {

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(customerService.deleteAllCustomers());
    }
}