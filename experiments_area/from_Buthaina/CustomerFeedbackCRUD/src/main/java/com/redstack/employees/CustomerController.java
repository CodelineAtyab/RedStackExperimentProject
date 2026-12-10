package com.redstack.employees;

import com.redstack.employees.service.CustomerService;
import com.redstack.employees.service.FeedbackService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    // POST
    @PostMapping
    public ResponseEntity<?> addCustomer(@RequestBody Customer customer) {

        if (customer.getId() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Customer ID is required"));
        }

        return ResponseEntity.status(201)
                .body(customerService.addCustomer(customer));
    }

    // GET all customers
    @GetMapping
    public ResponseEntity<?> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // GET customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomer(@PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Customer not found"));
        }

        return ResponseEntity.ok(customer);
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable String id,
            @RequestBody Customer updatedCustomer) {

        Customer customer = customerService.updateCustomer(id, updatedCustomer);

        if (customer == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Customer not found"));
        }

        return ResponseEntity.ok(customer);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {

        if (!customerService.deleteCustomer(id)) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Customer not found"));
        }

        feedbackService.deleteCustomerFeedback(id);

        return ResponseEntity.ok(
                Map.of("message", "Customer deleted successfully"));
    }

    // GET feedback belonging to a customer
    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getCustomerFeedback(@PathVariable String id) {

        if (customerService.getCustomerById(id) == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Customer not found"));
        }

        return ResponseEntity.ok(
                feedbackService.getCustomerFeedback(id));
    }
}