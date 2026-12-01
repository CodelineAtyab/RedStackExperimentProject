package com.example.empapi.controller;

import com.example.empapi.dto.CustomerRequest;
import com.example.empapi.dto.CustomerResponse;
import com.example.empapi.model.Customer;
import com.example.empapi.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // GET /customers -> 200 (an empty list is still 200)
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> responses = customerService.findAll().stream()
                .map((customer) -> new CustomerResponse(customer.getId(), customer.getName()))
                .toList();
        return ResponseEntity.ok(responses);
    }

    // GET /customers/{id} -> 200 or 404
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(@PathVariable String id) {
        Customer customer = customerService.findById(id);
        if (customer == null) {
            CustomerResponse notFound = new CustomerResponse(id, null)
                    .setMessage("Customer " + id + " not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }
        CustomerResponse response = new CustomerResponse(customer.getId(), customer.getName())
                .setMessage("Customer exists");
        return ResponseEntity.ok(response);
    }

    // POST /customers -> 201 or 400
    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(@RequestBody CustomerRequest request) {
        if (request.name == null || request.name.isBlank()) {
            CustomerResponse badRequest = new CustomerResponse(null, null)
                    .setMessage("name is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }

        // request DTO -> model (by hand)
        Customer customer = new Customer(request.name);
        Customer saved = customerService.create(customer);

        // model -> response DTO (by hand), using the chained method
        CustomerResponse response = new CustomerResponse(saved.getId(), saved.getName())
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PATCH /customers/{id} -> 200, 400 or 404 (400 check first, then 404)
    @PatchMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable String id,
                                                           @RequestBody CustomerRequest request) {
        if (request.name == null || request.name.isBlank()) {
            CustomerResponse badRequest = new CustomerResponse(id, null)
                    .setMessage("name is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }
        if (customerService.findById(id) == null) {
            CustomerResponse notFound = new CustomerResponse(id, null)
                    .setMessage("Customer " + id + " not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }

        Customer updated = customerService.update(id, request.name);
        CustomerResponse response = new CustomerResponse(updated.getId(), updated.getName())
                .setMessage("Updated");
        return ResponseEntity.ok(response);
    }

    // DELETE /customers/{id} -> 202 or 404
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {
        if (customerService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer " + id + " not found");
        }
        customerService.delete(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Customer " + id + " deleted");
    }

    // DELETE /customers -> 202
    @DeleteMapping
    public ResponseEntity<String> deleteAllCustomers() {
        customerService.deleteAll();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("All customers deleted");
    }
}
