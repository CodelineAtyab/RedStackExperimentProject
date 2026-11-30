package com.example.empapi.controller;

import com.example.empapi.dto.CustomerRequest;
import com.example.empapi.dto.CustomerResponse;
import com.example.empapi.model.Customer;
import com.example.empapi.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(@RequestBody CustomerRequest request) {
        // request DTO -> model (by hand)
        Customer customer = new Customer(request.name);
        Customer saved = customerService.create(customer);

        // model -> response DTO (by hand), using the chained method
        CustomerResponse response = new CustomerResponse(saved.getId(), saved.getName())
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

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
}
