package com.redstack.httpbasicauthrbac.controller;

import com.redstack.httpbasicauthrbac.dto.CustomerRequest;
import com.redstack.httpbasicauthrbac.dto.CustomerResponse;
import com.redstack.httpbasicauthrbac.model.Customer;
import com.redstack.httpbasicauthrbac.service.CustomerService;
import com.redstack.httpbasicauthrbac.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.UUID;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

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

        customer.setId(UUID.randomUUID().toString());
        customer.setName(customerRequest.getName());

        customerService.addCustomer(customer);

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

        customerService.updateCustomer(customer);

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

        feedbackService.deleteFeedbackByCustomerId(id);
        customerService.deleteCustomer(id);

        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
}