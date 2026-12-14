package com.redstack.controllerstatuscodes.controller;

import com.redstack.controllerstatuscodes.dto.CustomerRequest;
import com.redstack.controllerstatuscodes.dto.CustomerResponse;
import com.redstack.controllerstatuscodes.model.Customer;
import com.redstack.controllerstatuscodes.service.CustomerService;
import com.redstack.controllerstatuscodes.service.FeedbackService;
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

        ArrayList<CustomerResponse> customerResponses = new ArrayList<>();

        for (Customer customer : customerService.getAllCustomers()) {

            CustomerResponse response = new CustomerResponse(
                    customer.getId(),
                    customer.getName()
            );
            customerResponses.add(response);
        }
        return ResponseEntity.status(HttpStatus.OK).body(customerResponses);
    }

    // Get customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {

            CustomerResponse response = new CustomerResponse();
            response.setMessage("Customer " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Add customer
    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody(required = false) CustomerRequest customerRequest) {

        if (customerRequest == null ||
                customerRequest.getName() == null ||
                customerRequest.getName().trim().isEmpty()) {

            CustomerResponse response = new CustomerResponse();
            response.setMessage("Customer name is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        String id = UUID.randomUUID().toString();

        Customer customer = new Customer(id, customerRequest.getName());

        customerService.addCustomer(customer);

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update customer
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody(required = false) CustomerRequest customerRequest) {

        if (customerRequest == null ||
                customerRequest.getName() == null ||
                customerRequest.getName().trim().isEmpty()) {

            CustomerResponse response = new CustomerResponse();
            response.setMessage("Customer name is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {

            CustomerResponse response = new CustomerResponse();
            response.setMessage("Customer " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        customer = customerService.updateCustomer(
                id,
                customerRequest.getName()
        );

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Delete customer by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<CustomerResponse> deleteCustomer(
            @PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {

            CustomerResponse response = new CustomerResponse();
            response.setMessage("Customer " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        feedbackService.deleteFeedbackByCustomerId(id);
        customerService.deleteCustomer(id);

        CustomerResponse response = new CustomerResponse();
        response.setMessage("Customer " + id + " deleted");

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    // Delete all customers
    @DeleteMapping
    public ResponseEntity<CustomerResponse> deleteAllCustomers() {

        feedbackService.deleteAllFeedback();
        customerService.deleteAllCustomers();

        CustomerResponse response = new CustomerResponse();
        response.setMessage("All customers deleted");

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}