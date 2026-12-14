package com.example.FeedbackLinked.controller;


import com.example.FeedbackLinked.model.Customer;
import com.example.FeedbackLinked.model.Feedback;
import com.example.FeedbackLinked.service.CustomerService;
import com.example.FeedbackLinked.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<Customer> addCustomer(@RequestBody Customer customer) {
        return new ResponseEntity<>(
                customerService.addCustomer(customer),
                HttpStatus.CREATED);
    }

    // GET all customers
    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    // GET customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomer(@PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {
            return new ResponseEntity<>("Customer not found",
                    HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(customer, HttpStatus.OK);
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable String id,
            @RequestBody Customer updatedCustomer) {

        Customer customer = customerService.updateCustomer(id, updatedCustomer);

        if (customer == null) {
            return new ResponseEntity<>("Customer not found",
                    HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(customer, HttpStatus.OK);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {

        if (!customerService.deleteCustomer(id)) {
            return new ResponseEntity<>("Customer not found",
                    HttpStatus.NOT_FOUND);
        }

        feedbackService.deleteCustomerFeedback(id);

        return new ResponseEntity<>("Removed", HttpStatus.OK);
    }

    // GET feedback of one customer
    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getCustomerFeedback(@PathVariable String id) {

        if (customerService.getCustomerById(id) == null) {
            return new ResponseEntity<>("Customer not found",
                    HttpStatus.NOT_FOUND);
        }

        List<Feedback> customerFeedback =
                feedbackService.getCustomerFeedback(id);

        return new ResponseEntity<>(customerFeedback, HttpStatus.OK);
    }
}
