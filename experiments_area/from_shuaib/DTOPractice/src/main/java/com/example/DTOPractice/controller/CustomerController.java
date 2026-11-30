package com.example.DTOPractice.controller;

import com.example.DTOPractice.dto.CustomerRequest;
import com.example.DTOPractice.dto.CustomerResponse;
import com.example.DTOPractice.model.Customer;
import com.example.DTOPractice.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(@RequestBody CustomerRequest request) {
        Customer saved = customerService.create(request.name);

        CustomerResponse response = new CustomerResponse(saved.getId(), saved.getName())
                .setMessage("Created");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(@PathVariable String id) {
        Customer customer = customerService.findById(id);

        if (customer == null) {
            CustomerResponse notFound = new CustomerResponse(id, null)
                    .setMessage("Customer not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }

        CustomerResponse response = new CustomerResponse(customer.getId(), customer.getName())
                .setMessage("Customer exists");
        return ResponseEntity.ok(response);
    }
}