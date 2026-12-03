package com.RedStack.DeskAPIs.controller;

import com.RedStack.DeskAPIs.dto.CustomerRequest;
import com.RedStack.DeskAPIs.dto.CustomerResponse;
import com.RedStack.DeskAPIs.model.Customer;
import com.RedStack.DeskAPIs.service.CustomerService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(
            @RequestBody CustomerRequest request) {

        Customer customer = customerService.registerCustomer(request.name);

        CustomerResponse response = new CustomerResponse(
                customer.id,
                customer.name
        ).setMessage("Customer created")
                .setMessageType("Success");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(
            @PathVariable("id") String id) {

        Customer customer = customerService.getSpecificCustomer(id);

        if (customer != null) {

            CustomerResponse response = new CustomerResponse(
                    customer.id,
                    customer.name
            ).setMessage("Customer Exists")
                    .setMessageType("Info");

            return ResponseEntity.status(HttpStatus.OK).body(response);
        }

        CustomerResponse response = new CustomerResponse(
                id,
                null
        ).setMessage("Customer not found")
                .setMessageType("ERROR");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @GetMapping
    public ResponseEntity<ArrayList<CustomerResponse>> getAllCustomers() {

        ArrayList<CustomerResponse> responses = new ArrayList<>();

        for (Customer customer : customerService.getAllCustomers()) {

            CustomerResponse response = new CustomerResponse(
                    customer.id,
                    customer.name
            ).setMessage("Customer exists")
                    .setMessageType("Info");

            responses.add(response);
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(responses);
    }
}