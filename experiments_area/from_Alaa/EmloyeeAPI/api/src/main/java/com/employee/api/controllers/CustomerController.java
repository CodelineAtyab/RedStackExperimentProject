package com.employee.api.controllers;

import com.employee.api.models.Customer;
import com.employee.api.services.CustomerService;
import com.employee.api.services.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping(path = "/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    // GET all customers
    @GetMapping
    public ResponseEntity<ArrayList<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // GET customer by ID
    @GetMapping(path = "/{id}")
    public ResponseEntity<?> getSpecificCustomer(@PathVariable String id) {
        Customer customer = customerService.getSpecificCustomer(id);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer " + id + " not found");
        }
        return ResponseEntity.ok(customer);
    }

    // POST customer
    @PostMapping
    public ResponseEntity<Customer> registerCustomer(@RequestBody Customer newCustomer) {
        Customer customer = customerService.registerCustomer(newCustomer);
        return ResponseEntity.ok(customer);
    }

    // PUT customer
    @PutMapping(path = "/{id}")
    public ResponseEntity<?> updateCustomer(@PathVariable String id, @RequestBody Customer updatedCustomer) {
        Customer customer = customerService.updateCustomer(id, updatedCustomer);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer " + id + " not found");
        }
        return ResponseEntity.ok(customer);
    }

    // DELETE customer and associated feedback
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {
        Customer customer = customerService.deleteCustomer(id);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer " + id + " not found");
        }
        feedbackService.deleteCustomerFeedback(id);
        return ResponseEntity.ok(customer);
    }

    // GET feedback belonging to one customer
    @GetMapping(path = "/{id}/feedback")
    public ResponseEntity<?> getCustomerFeedback(@PathVariable String id) {
        if (!customerService.customerExists(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer " + id + " not found");
        }
        return ResponseEntity.ok(feedbackService.getCustomerFeedback(id));
    }
}