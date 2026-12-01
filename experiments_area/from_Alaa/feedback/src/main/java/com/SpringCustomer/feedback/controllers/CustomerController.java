package com.SpringCustomer.feedback.controllers;

import com.SpringCustomer.feedback.models.Customer;
import com.SpringCustomer.feedback.services.CustomerService;
import com.SpringCustomer.feedback.dto.CustomerRequest;
import com.SpringCustomer.feedback.dto.CustomerResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping(path = "/customers")
public class CustomerController {

    @Autowired
    CustomerService customerService;

    // GET - Get all customers
    @GetMapping
    public ResponseEntity<ArrayList<Customer>> getAllCustomers() {
        return ResponseEntity.status(HttpStatus.OK).body(customerService.getAllCustomers());
    }

    // GET - Get a specific customer
    @GetMapping(path = "/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(@PathVariable String id) {
        Customer fetchedCustomer = customerService.getSpecificCustomer(id);
        if (fetchedCustomer == null) {// Check if customer exists
            CustomerResponse response = new CustomerResponse(id, null, null).setMessage("Customer not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Convert model to response DTO using object chaining
        CustomerResponse response = new CustomerResponse(
                fetchedCustomer.getId(),
                fetchedCustomer.getName(),
                null
        ).setMessage("Customer found successfully");

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // POST - Register a new customer
    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(@RequestBody(required = false) CustomerRequest request) {
        // Validate the request body
        if (request == null || request.getName() == null || request.getName().isBlank()) {
            CustomerResponse response = new CustomerResponse(null, null, null).setMessage("Customer name is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Convert DTO to customer model
        Customer customer = new Customer(null, request.getName());
        Customer registeredCustomer = customerService.registerCustomer(customer);

        // Convert model to response DTO using object chaining
        CustomerResponse response = new CustomerResponse(
                registeredCustomer.getId(),
                registeredCustomer.getName(),
                null
        ).setMessage("Created");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PATCH - Update an existing customer
    @PatchMapping(path = "/{id}")
    public ResponseEntity<CustomerResponse> updateExistingCustomer(@PathVariable String id, @RequestBody(required = false) CustomerRequest request) {
        if (request == null || request.getName() == null || request.getName().isBlank()) {
            CustomerResponse response = new CustomerResponse(id, null, null).setMessage("Customer name is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Check if customer exists
        if (!customerService.customerExists(id)) {
            CustomerResponse response = new CustomerResponse(id, null, null).setMessage("Customer not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Convert request DTO to model
        Customer incomingCustomerObj = new Customer(null, request.getName());
        Customer updatedCustomer = customerService.updateExistingCustomer(id, incomingCustomerObj);

        // Convert model to response DTO
        CustomerResponse response = new CustomerResponse(
                updatedCustomer.getId(),
                updatedCustomer.getName(),
                null
        ).setMessage("Customer updated successfully");

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // DELETE - Delete a specific customer
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<String> deleteSpecific(@PathVariable String id) {
        Boolean deleted = customerService.deleteSpecific(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Customer deleted successfully");
    }

    // DELETE - Delete all customers
    @DeleteMapping
    public ResponseEntity<String> deleteAll() {
        customerService.deleteAll();
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("All customers deleted successfully");
    }
}