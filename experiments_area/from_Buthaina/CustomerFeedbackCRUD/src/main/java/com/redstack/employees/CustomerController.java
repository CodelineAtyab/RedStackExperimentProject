package com.redstack.employees;
import com.redstack.employees.dto.CustomerRequest;
import com.redstack.employees.dto.CustomerResponse;
import java.util.UUID;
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
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody CustomerRequest request) {

        Customer customer = new Customer();

        customer.setId(UUID.randomUUID().toString());
        customer.setName(request.getName());

        Customer created = customerService.addCustomer(customer);

        CustomerResponse response =
                new CustomerResponse(created.getId(), created.getName())
                        .setMessage("Created");

        return ResponseEntity.status(201).body(response);
    }

    // GET all customers
    @GetMapping
    public ResponseEntity<?> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // GET customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {
            return ResponseEntity.status(404)
                    .body(new CustomerResponse(id, null)
                            .setMessage("Customer not found"));
        }

        CustomerResponse response =
                new CustomerResponse(customer.getId(), customer.getName())
                        .setMessage("Customer exists");

        return ResponseEntity.ok(response);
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