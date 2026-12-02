package com.example.ObjectChaining.controller;

import com.example.ObjectChaining.dto.CustomerRequest;
import com.example.ObjectChaining.dto.CustomerResponse;
import com.example.ObjectChaining.dto.FeedbackResponse;
import com.example.ObjectChaining.model.Customer;
import com.example.ObjectChaining.model.Feedback;
import com.example.ObjectChaining.service.CustomerService;
import com.example.ObjectChaining.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    // POST
    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody(required = false) CustomerRequest request) {

        if (request == null) {
            CustomerResponse response = new CustomerResponse(
                    null, null, "Request body is required"
            );

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        if (request.getName() == null || request.getName().isBlank()) {
            CustomerResponse response = new CustomerResponse(
                    null, request.getName(), "Name is required"
            );

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        Customer customer = new Customer(null, request.getName());

        Customer newCustomer = customerService.addCustomer(customer);

        CustomerResponse response = new CustomerResponse(
                newCustomer.getId(),
                newCustomer.getName(),
                "Created"
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // GET all customers
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        List<Customer> customers = customerService.getAllCustomers();
        List<CustomerResponse> responses = new ArrayList<>();

        for (Customer customer : customers) {

            CustomerResponse response = new CustomerResponse(
                    customer.getId(),
                    customer.getName(),
                    "Customer exists"
            );

            responses.add(response);
        }

        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    // GET customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {
            CustomerResponse response = new CustomerResponse(
                    id, null, "Customer not found"
            );

            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName(),
                "Customer exists"
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody(required = false) CustomerRequest request) {

        if (request == null) {
            CustomerResponse response = new CustomerResponse(
                    id, null, "Request body is required"
            );

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        if (request.getName() == null || request.getName().isBlank()) {
            CustomerResponse response = new CustomerResponse(
                    id, request.getName(), "Name is required"
            );

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        if (customerService.getCustomerById(id) == null) {
            CustomerResponse response = new CustomerResponse(
                    id, null, "Customer not found"
            );

            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        Customer updatedCustomer = new Customer(id, request.getName());

        Customer customer = customerService.updateCustomer(id, updatedCustomer);

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName(),
                "Updated"
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {

        if (customerService.getCustomerById(id) == null) {
            return new ResponseEntity<>(
                    "Customer not found", HttpStatus.NOT_FOUND
            );
        }

        customerService.deleteCustomer(id);
        feedbackService.deleteCustomerFeedback(id);

        return new ResponseEntity<>(
                "Customer " + id + " deleted", HttpStatus.ACCEPTED
        );
    }

    // GET feedback of one customer
    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getCustomerFeedback(
            @PathVariable String id) {

        if (customerService.getCustomerById(id) == null) {
            return new ResponseEntity<>(
                    "Customer " + id + " not found",
                    HttpStatus.NOT_FOUND
            );
        }

        List<Feedback> customerFeedback =
                feedbackService.getCustomerFeedback(id);

        List<FeedbackResponse> responses = customerFeedback.stream()
                .map(feedback -> new FeedbackResponse(
                        feedback.getId(),
                        feedback.getMessage(),
                        feedback.getCustomerId(),
                        feedback.getType(),
                        "Feedback exists"
                ))
                .toList();

        return new ResponseEntity<>(responses, HttpStatus.OK);
    }
}