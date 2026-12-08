
package com.example.DTO.Controller;

import com.example.DTO.Customer;
import com.example.DTO.CustomerRequest;
import com.example.DTO.CustomerResponse;
import com.example.DTO.Service.CustomerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    private final Map<String, String> customerIdsByUsername = new HashMap<>();

    @GetMapping("/id/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable String id) {

        return customerService.getCustomerById(id)
                .map(customer -> {
                    CustomerResponse response = new CustomerResponse()
                            .setCustomerId(customer.id);

                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    log.warn("Customer with ID {} was not found", id);

                    CustomerResponse response = new CustomerResponse()
                            .setCustomerMessage("ID not found");

                    return ResponseEntity.status(404).body(response);
                });



    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerNewCustomer(
            @RequestBody CustomerRequest request) {

        Customer customer = new Customer();
        customer.name = request.name;

        customerService.saveCustomer(customer);

        if (request.username != null && !request.username.isBlank()) {
            customerIdsByUsername.put(request.username, customer.id);
        }

        CustomerResponse response = new CustomerResponse()
                .setCustomerId(customer.id)
                .setCustomerMessage("Created");

        return ResponseEntity.status(201).body(response);
    }

    @GetMapping
    public java.util.List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody CustomerRequest request) {

        return customerService.getCustomerById(id)
                .map(customer -> {

                    customer.name = request.name;
                    customerService.saveCustomer(customer);

                    CustomerResponse response = new CustomerResponse()
                            .setCustomerId(customer.id)
                            .setCustomerMessage("Updated");

                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    CustomerResponse response = new CustomerResponse()
                            .setCustomerMessage("ID not found");

                    return ResponseEntity.status(404).body(response);
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CustomerResponse> deleteCustomer(@PathVariable String id) {

        if (customerService.getCustomerById(id).isPresent()) {

            customerIdsByUsername.values().remove(id);
            customerService.deleteCustomer(id);

            return ResponseEntity.noContent().build();
        }

        CustomerResponse response = new CustomerResponse()
                .setCustomerMessage("ID not found");

        return ResponseEntity.status(404).body(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getMyProfile(Authentication authentication) {

        String username = authentication.getName();

        String customerId = customerIdsByUsername.get(username);

        if (customerId == null) {
            return ResponseEntity.status(403).build();
        }

        return customerService.getCustomerById(customerId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    @GetMapping("/search")
    public ResponseEntity<List<Customer>> searchCustomers(@RequestParam String text) {
        return ResponseEntity.ok(customerService.searchCustomers(text));
    }


    private static final Logger log =
            LoggerFactory.getLogger(CustomerController.class);
}
