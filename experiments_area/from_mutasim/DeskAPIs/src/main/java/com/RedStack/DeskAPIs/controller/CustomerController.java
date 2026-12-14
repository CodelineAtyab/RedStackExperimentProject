package com.RedStack.DeskAPIs.controller;

import com.RedStack.DeskAPIs.dto.CustomerRequest;
import com.RedStack.DeskAPIs.dto.CustomerResponse;
import com.RedStack.DeskAPIs.model.Customer;
import com.RedStack.DeskAPIs.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(
            @RequestBody(required = false) CustomerRequest request) {
        if (request == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new CustomerResponse(null, null)
                            .setMessage("Request body is required")
                            .setMessageType("Error"));
        }
        if (request.name == null || request.name.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new CustomerResponse(null, null)
                            .setMessage("Customer name is required")
                            .setMessageType("Error"));
        }
        Customer customer = customerService.registerCustomer(request.name);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new CustomerResponse(customer.id, customer.name)
                        .setMessage("Customer created")
                        .setMessageType("Success"));
    }

    @GetMapping
    public ResponseEntity<ArrayList<CustomerResponse>> getAllCustomers() {
        ArrayList<CustomerResponse> responses = new ArrayList<>();
        for (Customer customer : customerService.getAllCustomers()) {
            responses.add(new CustomerResponse(customer.id, customer.name)
                    .setMessage("Customer exists")
                    .setMessageType("Info"));
        }
        return ResponseEntity.status(HttpStatus.OK).body(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(
            @PathVariable("id") String id) {
        Customer customer = customerService.getSpecificCustomer(id);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new CustomerResponse(id, null)
                            .setMessage("Customer " + id + " not found")
                            .setMessageType("Error"));
        }
        return ResponseEntity.status(HttpStatus.OK).body(
                new CustomerResponse(customer.id, customer.name)
                        .setMessage("Customer exists")
                        .setMessageType("Info"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable("id") String id,
            @RequestBody(required = false) CustomerRequest request) {
        if (request == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new CustomerResponse(null, null)
                            .setMessage("Request body is required")
                            .setMessageType("Error"));
        }
        if (request.name == null || request.name.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new CustomerResponse(null, null)
                            .setMessage("Customer name is required")
                            .setMessageType("Error"));
        }
        if (!customerService.customerExists(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new CustomerResponse(id, null)
                            .setMessage("Customer " + id + " not found")
                            .setMessageType("Error"));
        }
        Customer customer = customerService.updateCustomer(id, request.name);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new CustomerResponse(id, null)
                            .setMessage("Customer " + id + " not found")
                            .setMessageType("Error"));
        }
        return ResponseEntity.status(HttpStatus.OK).body(
                new CustomerResponse(customer.id, customer.name)
                        .setMessage("Customer updated")
                        .setMessageType("Success"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CustomerResponse> deleteCustomer(
            @PathVariable("id") String id) {
        if (!customerService.customerExists(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new CustomerResponse(id, null)
                            .setMessage("Customer " + id + " not found")
                            .setMessageType("Error"));
        }
        if (!customerService.deleteCustomer(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new CustomerResponse(id, null)
                            .setMessage("Customer " + id + " not found")
                            .setMessageType("Error"));
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(
                new CustomerResponse(id, null)
                        .setMessage("Customer " + id + " deleted")
                        .setMessageType("Success"));
    }

    @DeleteMapping
    public ResponseEntity<CustomerResponse> deleteAllCustomers() {
        customerService.deleteAllCustomers();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(
                new CustomerResponse(null, null)
                        .setMessage("All customers deleted")
                        .setMessageType("Success"));
    }

}