package com.redstack.objectchainingpart2.controller;

import com.redstack.objectchainingpart2.dto.CustomerRequest;
import com.redstack.objectchainingpart2.dto.CustomerResponse;
import com.redstack.objectchainingpart2.model.Customer;
import com.redstack.objectchainingpart2.service.CustomerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    // Get all customers
    @GetMapping
    public ResponseEntity<ArrayList<CustomerResponse>> getAllCustomers() {

        ArrayList<CustomerResponse> customerResponses = new ArrayList<>();

        for (Customer customer : customerService.getAllCustomers()) {

            CustomerResponse response = new CustomerResponse(customer.getId())
                    .setName(customer.getName())
                    .setMessage("Customer found");

            customerResponses.add(response);
        }

        return ResponseEntity.ok(customerResponses);
    }

    // Get customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {

            CustomerResponse response = new CustomerResponse(id)
                    .setMessage("Customer not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        CustomerResponse response = new CustomerResponse(customer.getId())
                .setName(customer.getName())
                .setMessage("Customer exists");

        return ResponseEntity.ok(response);
    }

    // Add customer
    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody CustomerRequest customerRequest) {

        String id = "c" + (customerService.getAllCustomers().size() + 1);

        Customer customer = new Customer(
                id,
                customerRequest.getName()
        );

        Customer createdCustomer = customerService.addCustomer(customer);

        CustomerResponse response = new CustomerResponse(createdCustomer.getId())
                .setName(createdCustomer.getName())
                .setMessage("Customer created");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }
}
