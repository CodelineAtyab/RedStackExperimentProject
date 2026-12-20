package com.redstack.employeeApi.Controllers;

import com.redstack.employeeApi.Customer;
import com.redstack.employeeApi.Feedback;
import com.redstack.employeeApi.services.FeedbackService;
import com.redstack.employeeApi.services.CustomerService;
import com.redstack.employeeApi.dto.CustomerRequest;
import com.redstack.employeeApi.dto.CustomerResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import com.redstack.employeeApi.CustomerUserStore;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/customers")
@SecurityRequirement(name = "basicAuth")
public class CustomerController {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private FeedbackService feedbackService;
    @Autowired
    private CustomerUserStore customerUserStore;

    //Get all customers
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<?> getAllCustomers() {

        List<Customer> customers = customerService.getCustomers();

        List<CustomerResponse> responses = new ArrayList<>();

        for (Customer customer : customers) {
            CustomerResponse response = new CustomerResponse(
                    customer.getId(),
                    customer.getName(),
                    "Customer exists"
            );
            responses.add(response);
        }
        return ResponseEntity.ok(responses);
    }
    // Get the logged-in customer's profile
    @GetMapping("/profile")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<?> getCustomerProfile(Authentication authentication) {
        // Get the logged-in username
        String username = authentication.getName();

        // Find the customer ID linked to this username
        String customerId = customerUserStore.getCustomerId(username);
        // Check if this user has a customer ID
        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No customer profile found for this user");
        }
        // Get the customer's profile
        Customer customer = customerService.getCustomerById(customerId);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }
        // Return only this customer's profile
        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName(),
                "Customer profile found"
        );
        return ResponseEntity.ok(response);
    }

    //Get one customer
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(@PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {
            CustomerResponse response = new CustomerResponse(
                    id, null, "Customer not found"
            );

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName(),
                "Customer exists"
        );

        return ResponseEntity.ok(response);
    }

    //Add customer
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @RequestBody CustomerRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            CustomerResponse response = new CustomerResponse(
                    null, null, "Name is required"
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        Customer customer = new Customer(null, request.getName());
        Customer savedCustomer = customerService.addCustomer(customer);
        CustomerResponse response = new CustomerResponse(
                savedCustomer.getId(),
                savedCustomer.getName(),
                "Created"
        ).setMessage("Customer created successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    //Update customer (uses the id from the URL)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable String id,
            @RequestBody Customer customer) {
        if (customer.getName() == null || customer.getName().isBlank()) {
            return ResponseEntity.badRequest().body("Customer name is required");
        }

        Customer updatedCustomer = customerService.updateCustomer(id, customer);

        if (updatedCustomer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer with id " + id + " not found");
        }
        return ResponseEntity.ok("Customer updated");
    }

    //Delete customer and all of their feedback
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {

        if (!customerService.customerExists(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer with id " + id + " not found");
        }
        feedbackService.deleteFeedbackByCustomerId(id);

        customerService.deleteCustomer(id);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Customer deleted");
    }


    //Get all feedback that belongs to one specific customer
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getCustomerFeedback(@PathVariable String id) {

        if (!customerService.customerExists(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer with id " + id + " not found");
        }
        List<Feedback> customerFeedbacks = feedbackService.getFeedbackByCustomerId(id);
        return ResponseEntity.ok(customerFeedbacks);
    }
}