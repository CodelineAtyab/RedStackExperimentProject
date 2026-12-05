package com.redstack.feedbackcrudcustomerlink.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redstack.feedbackcrudcustomerlink.dto.CustomerRequest;
import com.redstack.feedbackcrudcustomerlink.dto.CustomerResponse;
import com.redstack.feedbackcrudcustomerlink.model.Customer;
import com.redstack.feedbackcrudcustomerlink.service.CustomerService;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<?> getSpecificCustomer(@PathVariable String id) {
        Optional<Customer> customer = customerService.getCustomerById(id);
        if (customer.isPresent()) {
            return ResponseEntity.ok(customer.get());
        }
        return customerNotFound(id);
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CustomerRequest request) {
        Customer customer = new Customer();
        customer.id = UUID.randomUUID().toString();
        customer.name = request.getName();
        Customer created = customerService.createCustomer(customer);
        CustomerResponse response = new CustomerResponse(created.id, created.name, null)
                .setMessageType("Customer created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(path = "/{id}")
    public ResponseEntity<?> updateCustomer(@PathVariable String id, @RequestBody CustomerRequest request) {
        Customer customer = new Customer();
        customer.name = request.getName();
        Optional<Customer> updated = customerService.updateCustomer(id, customer);
        if (updated.isPresent()) {
            Customer saved = updated.get();
            return ResponseEntity.ok(new CustomerResponse(saved.id, saved.name, "Customer updated"));
        }
        return customerNotFound(id);
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {
        if (customerService.customerHasFeedback(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Customer has feedback and cannot be deleted: id=" + id);
        }
        if (customerService.deleteCustomer(id)) {
            return ResponseEntity.ok("Customer deleted: id=" + id);
        }
        return customerNotFound(id);
    }

    private ResponseEntity<String> customerNotFound(String id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found: id=" + id);
    }
}
