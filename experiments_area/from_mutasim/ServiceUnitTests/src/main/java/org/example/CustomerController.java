package org.example;

import org.example.dto.CustomerRequest;
import org.example.dto.CustomerResponse;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.example.service.CustomerService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    // GET all customers
    @GetMapping
    public List<Customer> getAll() {
        return service.getAll();
    }

    // GET customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getOne(
            @PathVariable String id) {
        try {
            Customer customer = service.getOne(id);
            return ResponseEntity.ok(new CustomerResponse(customer.id, customer.name).setMessage("Customer exists"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(404).body(new CustomerResponse(id, null).setMessage("Customer not found"));
        }
    }

    // POST create customer
    @PostMapping
    public ResponseEntity<CustomerResponse> create(
            @RequestBody CustomerRequest request) {
        Customer customer = service.create(request.name);
        return ResponseEntity.status(201).body(new CustomerResponse(customer.id, customer.name).setMessage("Customer created"));
    }

    // PUT update customer
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable String id,
            @RequestBody Customer replacement) {
        try {
            return ResponseEntity.ok(service.update(id, replacement));
        } catch (NoSuchElementException e) {
            return notFound(id);
        }
    }

    // DELETE customer
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        try {
            service.delete(id);
            return ResponseEntity.ok(Map.of("message", "Customer " + id + " and their feedback removed"));
        } catch (NoSuchElementException e) {
            return notFound(id);
        }
    }

    // GET feedback for a customer
    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getFeedbackForCustomer(
            @PathVariable String id) {
        try {
            return ResponseEntity.ok(service.getFeedbackForCustomer(id));
        } catch (NoSuchElementException e) {
            return notFound(id);
        }
    }

    private ResponseEntity<Map<String, String>> notFound(String id) {

        return ResponseEntity.status(404).body(
                Map.of("message",
                        "Customer with id " + id + " not found")
        );
    }
}
