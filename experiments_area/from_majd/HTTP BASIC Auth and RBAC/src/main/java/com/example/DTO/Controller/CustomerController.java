
package com.example.DTO.Controller;

import com.example.DTO.Customer;
import com.example.DTO.CustomerRequest;
import com.example.DTO.CustomerResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    public ArrayList<Customer> alCustomer = new ArrayList<>();

    private final Map<String, String> customerIdsByUsername = new HashMap<>();

    @GetMapping("/id/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable String id) {
        for (Customer customer : alCustomer) {
            if (customer.id != null && customer.id.equals(id)) {
                CustomerResponse response = new CustomerResponse()
                        .setCustomerId(customer.id);

                return ResponseEntity.ok(response);
            }
        }

        CustomerResponse response = new CustomerResponse()
                .setCustomerMessage("ID not found");

        return ResponseEntity.status(404).body(response);
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerNewCustomer(
            @RequestBody CustomerRequest request) {

        Customer customer = new Customer();
        customer.id = UUID.randomUUID().toString();
        customer.name = request.name;

        alCustomer.add(customer);

        if (request.username != null && !request.username.isBlank()) {
            customerIdsByUsername.put(request.username, customer.id);
        }

        CustomerResponse response = new CustomerResponse()
                .setCustomerId(customer.id)
                .setCustomerMessage("Created");

        return ResponseEntity.status(201).body(response);
    }

    @GetMapping
    public ArrayList<Customer> getAllCustomers() {
        return alCustomer;
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody CustomerRequest request) {

        for (Customer customer : alCustomer) {
            if (customer.id != null && customer.id.equals(id)) {

                customer.name = request.name;

                CustomerResponse response = new CustomerResponse()
                        .setCustomerId(customer.id)
                        .setCustomerMessage("Updated");

                return ResponseEntity.ok(response);
            }
        }

        CustomerResponse response = new CustomerResponse()
                .setCustomerMessage("ID not found");

        return ResponseEntity.status(404).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CustomerResponse> deleteCustomer(@PathVariable String id) {

        for (Customer customer : alCustomer) {
            if (customer.id != null && customer.id.equals(id)) {

                customerIdsByUsername.values().remove(customer.id);
                alCustomer.remove(customer);

                return ResponseEntity.noContent().build();
            }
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

        for (Customer customer : alCustomer) {
            if (customer.id != null && customer.id.equals(customerId)) {
                return ResponseEntity.ok(customer);
            }
        }

        return ResponseEntity.notFound().build();
    }
}
