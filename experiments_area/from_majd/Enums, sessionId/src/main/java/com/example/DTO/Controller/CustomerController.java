package com.example.DTO.Controller;

import com.example.DTO.Customer;
import com.example.DTO.CustomerRequest;
import com.example.DTO.CustomerResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.UUID;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    public ArrayList<Customer> alCustomer = new ArrayList<>();

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable String id) {
        for (Customer customer : alCustomer) {
            if (customer.id != null && customer.id.equals(id)) {
                CustomerResponse customerResponseFound = new CustomerResponse()
                        .setCustomerId(customer.id);

                return ResponseEntity.ok(customerResponseFound);
            }
        }

        CustomerResponse customerResponseFoundNotFound = new CustomerResponse()
                .setCustomerMessage("ID not found");

        return ResponseEntity.status(404).body(customerResponseFoundNotFound);
    }

    @PostMapping()
    public ResponseEntity<CustomerResponse> registerNewCustomer(@RequestBody CustomerRequest request) {
        Customer customer = new Customer();
        customer.id = UUID.randomUUID().toString();
        customer.name = request.name;

        alCustomer.add(customer);

        CustomerResponse response = new CustomerResponse()
                .setCustomerId(customer.id)
                .setCustomerMessage("Created");

        return ResponseEntity.status(201).body(response);
    }


    @GetMapping
    public ArrayList<Customer> getAllCustomers(){
        return alCustomer;
    }
}