package com.example.RestControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Optional;

@RestController
@RequestMapping(path = "/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping
    public ArrayList<Customer> getAllCustomers() {
        return customerService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSpecificCustomer(@PathVariable String id) {
        Optional<Customer> found = customerService.getById(id);

        if (found.isEmpty()) {
            return ResponseEntity.status(404).body("Customer not found");
        }

        return ResponseEntity.ok(found.get());
    }

    @PostMapping
    public Customer registerCustomer(@RequestBody Customer incomingCustomerObj) {
        return customerService.add(incomingCustomerObj);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(@PathVariable String id, @RequestBody Customer updatedCustomer) {
        Optional<Customer> updated = customerService.update(id, updatedCustomer);

        if (updated.isEmpty()) {
            return ResponseEntity.status(404).body("Customer not found");
        }

        return ResponseEntity.ok(updated.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {
        boolean deleted = customerService.delete(id);

        if (!deleted) {
            return ResponseEntity.status(404).body("Customer not found");
        }

        feedbackService.deleteByCustomerId(id);

        return ResponseEntity.ok("Customer deleted successfully");
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getCustomerFeedback(@PathVariable String id) {
        if (!customerService.exists(id)) {
            return ResponseEntity.status(404).body("Customer not found");
        }

        return ResponseEntity.ok(feedbackService.getByCustomerId(id));
    }
}