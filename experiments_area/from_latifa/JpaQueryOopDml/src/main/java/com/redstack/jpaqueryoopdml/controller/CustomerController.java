package com.redstack.jpaqueryoopdml.controller;

import com.redstack.jpaqueryoopdml.dto.CustomerRequest;
import com.redstack.jpaqueryoopdml.dto.CustomerResponse;
import com.redstack.jpaqueryoopdml.model.Customer;
import com.redstack.jpaqueryoopdml.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private static final Logger log =
            LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerService customerService;

    // Get all customers
    @GetMapping
    public ResponseEntity<ArrayList<CustomerResponse>> getAllCustomers() {

        ArrayList<CustomerResponse> responses = new ArrayList<>();

        for (Customer customer : customerService.getAllCustomers()) {
            CustomerResponse response = new CustomerResponse();
            response.setId(customer.getId());
            response.setName(customer.getName());
            responses.add(response);
        }

        return ResponseEntity.ok(responses);
    }

    // Get customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable String id) {

        Customer customer = customerService.getSpecificCustomer(id);

        if (customer == null) {
            return ResponseEntity.notFound().build();
        }

        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());

        return ResponseEntity.ok(response);
    }

    // Add customer
    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody(required = false) CustomerRequest customerRequest) {

        if (customerRequest == null ||
                customerRequest.getName() == null ||
                customerRequest.getName().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Customer customer = new Customer();
        customer.setName(customerRequest.getName());

        customer = customerService.addCustomer(customer);

        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update customer
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody(required = false) CustomerRequest customerRequest) {

        Customer customer = customerService.getSpecificCustomer(id);

        if (customer == null) {
            return ResponseEntity.notFound().build();
        }

        if (customerRequest == null ||
                customerRequest.getName() == null ||
                customerRequest.getName().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        customer.setName(customerRequest.getName());
        customer = customerService.updateCustomer(customer);

        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());

        return ResponseEntity.ok(response);
    }

    // Delete customer
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(
            @PathVariable String id) {

        Customer customer = customerService.getSpecificCustomer(id);

        if (customer == null) {
            return ResponseEntity.notFound().build();
        }

        customerService.deleteCustomer(id);

        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    // Task #860 - Search customers by name
    @GetMapping("/search")
    public ResponseEntity<ArrayList<CustomerResponse>> searchCustomersByName(
            @RequestParam String text) {

        ArrayList<CustomerResponse> responses = new ArrayList<>();

        for (Customer customer : customerService.searchCustomersByName(text)) {
            CustomerResponse response = new CustomerResponse();
            response.setId(customer.getId());
            response.setName(customer.getName());
            responses.add(response);
        }

        log.info("Customer search returned {} results", responses.size());

        if (responses.isEmpty()) {
            log.warn("Customer search returned no results");
        }

        return ResponseEntity.ok(responses);
    }
}