package com.SpringCustomer.feedback.controllers;

import com.SpringCustomer.feedback.models.Customer;
import com.SpringCustomer.feedback.services.CustomerService;
import com.SpringCustomer.feedback.dto.CustomerRequest;
import com.SpringCustomer.feedback.dto.CustomerResponse;
import com.SpringCustomer.feedback.services.UserAccountService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.SpringCustomer.feedback.models.Feedback;
import com.SpringCustomer.feedback.services.FeedbackService;

import java.util.List;

@RestController
@RequestMapping(path = "/customers")
public class CustomerController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    CustomerService customerService;

    @Autowired
    UserAccountService userAccountService;

    @Autowired
    FeedbackService feedbackService;
    // GET - Get all customers
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        List<CustomerResponse> customers = customerService
                .getAllCustomers()
                .stream()
                .map(customer -> new CustomerResponse(
                        customer.getId(),
                        customer.getName(),
                        null
                ))
                .toList();

        return ResponseEntity.status(HttpStatus.OK)
                .body(customers);
    }

    // GET - Get a specific customer
    @GetMapping(path = "/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(
            @PathVariable String id) {

        Customer fetchedCustomer =
                customerService.getSpecificCustomer(id);

        // Check if customer exists
        if (fetchedCustomer == null) {

            CustomerResponse response =
                    new CustomerResponse(id, null, null)
                            .setMessage("Customer not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        // Convert model to response DTO
        CustomerResponse response = new CustomerResponse(
                fetchedCustomer.getId(),
                fetchedCustomer.getName(),
                null
        ).setMessage("Customer found successfully");

        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
    //search a customer
    @GetMapping(path = "/search")
    public ResponseEntity<List<CustomerResponse>> getCustomerSpecificName(@RequestParam String text) {
        List<CustomerResponse> customers = customerService.getCustomerSpecificName(text)
                .stream()
                .map(customer -> new CustomerResponse(customer.getId(), customer.getName(), null))
                .toList();

        log.info("Customer search returned {} results", customers.size());

        if (customers.isEmpty()) {
            log.warn("No customers found for the search");
        }

        return ResponseEntity.status(HttpStatus.OK).body(customers);
    }

    // POST - Register a new customer
    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(
            @RequestBody(required = false) CustomerRequest request) {

        // Validate the request body
        if (request == null || request.getName() == null
                || request.getName().isBlank()) {

            CustomerResponse response =
                    new CustomerResponse(null, null, null)
                            .setMessage("Customer name is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        // Convert DTO to customer model
        Customer customer = new Customer();
        customer.setName(request.getName());

        Customer registeredCustomer =
                customerService.registerCustomer(customer);

        // Convert model to response DTO
        CustomerResponse response = new CustomerResponse(
                registeredCustomer.getId(),
                registeredCustomer.getName(),
                null
        ).setMessage("Created");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // PATCH - Update an existing customer
    @PatchMapping(path = "/{id}")
    public ResponseEntity<CustomerResponse> updateExistingCustomer(
            @PathVariable String id,
            @RequestBody(required = false) CustomerRequest request) {

        // Validate request
        if (request == null || request.getName() == null
                || request.getName().isBlank()) {

            CustomerResponse response =
                    new CustomerResponse(id, null, null)
                            .setMessage("Customer name is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        // Convert request DTO to model
        Customer incomingCustomerObj = new Customer();
        incomingCustomerObj.setName(request.getName());

        if (!customerService.customerExists(id)) {

            CustomerResponse response =
                    new CustomerResponse(id, null, null)
                            .setMessage("Customer not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }
        
        Customer updatedCustomer =
                customerService.updateExistingCustomer(
                        id, incomingCustomerObj);

        // Check if customer exists
        if (updatedCustomer == null) {

            CustomerResponse response =
                    new CustomerResponse(id, null, null)
                            .setMessage("Customer not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        // Convert model to response DTO
        CustomerResponse response = new CustomerResponse(
                updatedCustomer.getId(),
                updatedCustomer.getName(),
                null
        ).setMessage("Customer updated successfully");

        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    // DELETE - Delete a specific customer
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<String> deleteSpecific(@PathVariable String id) {

        if (!customerService.customerExists(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found");
        }

        for (Feedback feedback : feedbackService.getAllFeedback()) {
            if (feedback.getCustomer() != null && id.equals(feedback.getCustomer().getId())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Customer has related feedback");
            }
        }

        customerService.deleteSpecific(id);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Customer deleted successfully");
    }

    // DELETE - Delete all customers
    @DeleteMapping
    public ResponseEntity<String> deleteAll() {

        for (Feedback feedback : feedbackService.getAllFeedback()) {
            if (feedback.getCustomer() != null) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Customers have related feedback");
            }
        }

        customerService.deleteAll();

        return ResponseEntity.status(HttpStatus.ACCEPTED).body("All customers deleted successfully");
    }

    // GET - Profile endpoint
    @GetMapping(path = "/profile")
    public ResponseEntity<CustomerResponse> getProfile(
            Authentication authentication) {

        String username = authentication.getName();

        String customerId =
                userAccountService.getCustomerId(username);

        // Check if the account is linked to a customer
        if (customerId == null) {

            CustomerResponse response =
                    new CustomerResponse(
                            null, null, "Customer not found");

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(response);
        }

        Customer fetchedCustomer =
                customerService.getSpecificCustomer(customerId);

        if (fetchedCustomer == null) {

            CustomerResponse response =
                    new CustomerResponse(
                            customerId, null, "Customer not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        // Convert customer model to response DTO
        CustomerResponse response = new CustomerResponse(
                fetchedCustomer.getId(),
                fetchedCustomer.getName(),
                "Profile retrieved successfully"
        );

        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
}