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
    public ArrayList<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    // GET - Get a specific customer
    @GetMapping(path = "/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(@PathVariable String id){
        Customer fetchedCustomer = customerService.getSpecificCustomer(id);
        if (fetchedCustomer==null){
            CustomerResponse response = new CustomerResponse(id, null, null).setMessage("Customer not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        CustomerResponse response = new CustomerResponse(// Convert model to response DTO using object chaining
                fetchedCustomer.getId(),
                fetchedCustomer.getName(),
                null
        ).setMessage("succesfull");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // POST - Register a new customer
    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(@RequestBody CustomerRequest request) {
        Customer customer = new Customer(null, request.getName());//convert DTO to customer
        Customer registeredCustomer = customerService.registerCustomer(customer);
        CustomerResponse response = new CustomerResponse(// Convert model to response DTO using object chaining
                registeredCustomer.getId(),
                registeredCustomer.getName(),
                null
        ).setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PATCH - Update an existing customer
    @PatchMapping(path = "/{id}")
    public ResponseEntity<Customer> updateExistingCustomer(@PathVariable String id, @RequestBody Customer incomingCustomerObj) {
        Customer updatedCustomer = customerService.updateExistingCustomer(id, incomingCustomerObj);
        if (updatedCustomer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(updatedCustomer);
    }

    // DELETE - Delete a specific customer
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Boolean> deleteSpecific(@PathVariable String id) {
        Boolean deleted = customerService.deleteSpecific(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(false);
        }
        return ResponseEntity.status(HttpStatus.OK).body(true);
    }

    // DELETE - Delete all customers
    @DeleteMapping
    public Boolean deleteAll() {
        return customerService.deleteAll();
    }
}