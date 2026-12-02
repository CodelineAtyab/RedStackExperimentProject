package com.RedStack.DeskAPIs.controller;

import com.RedStack.DeskAPIs.dto.CustomerRequest;
import com.RedStack.DeskAPIs.dto.CustomerResponse;
import com.RedStack.DeskAPIs.model.Customer;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final ArrayList<Customer> customers = new ArrayList<>();


    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(
            @RequestBody CustomerRequest request) {


        String id = "c" + (customers.size() + 1);
        Customer customer = new Customer(id, request.name);
        customers.add(customer);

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
        for  (Customer customer : customers) {
            if (customer.id.equals(id)) {
                CustomerResponse response = new CustomerResponse(
                        customer.id,
                        customer.name
                ).setMessage("Customer Exists").setMessageType("Info");

                return ResponseEntity.status(HttpStatus.OK).body(response);
            }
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

        for (Customer customer : customers) {

            CustomerResponse response = new CustomerResponse(
                    customer.id,
                    customer.name
            ).setMessage("Customer exists").setMessageType("Info");

            responses.add(response);
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(responses);
    }
}
