package com.example.OracleJPA.controller;
import com.example.OracleJPA.dto.CustomerResponse;
import com.example.OracleJPA.model.Customer;
import com.example.OracleJPA.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    // used to log messages and warnings
    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);
    //
    @Autowired
    private CustomerService customerService;

    // GET all customers - ADMIN only
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        List<Customer> customers = customerService.getAllCustomers();
        List<CustomerResponse> responses = new ArrayList<>();

        for (Customer customer : customers) {
            CustomerResponse response = new CustomerResponse(
                    customer.getId(),
                    customer.getName(),
                    "Customer found"
            );

            responses.add(response);
        }

        return ResponseEntity.ok(responses);
    }

    // GET customer by ID - ADMIN only
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName(),
                "Customer found"
        );

        return ResponseEntity.ok(response);
    }

    // CREATE customer - ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody Customer customer) {

        Customer savedCustomer = customerService.addCustomer(customer);

        CustomerResponse response = new CustomerResponse(
                savedCustomer.getId(),
                savedCustomer.getName(),
                "Customer created"
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // UPDATE customer - ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody Customer updatedCustomer) {

        Customer customer = customerService.updateCustomer(id, updatedCustomer);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName(),
                "Customer updated"
        );

        return ResponseEntity.ok(response);
    }

    // DELETE customer - ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable String id) {

        boolean deleted = customerService.deleteCustomer(id);

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.noContent().build();
    }

    // GET logged-in customer's profile - CUSTOMER only
    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerResponse> getMyProfile(
            Authentication authentication) {

        String username = authentication.getName();

        String customerId =
                customerService.getCustomerIdByUsername(username);

        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Customer customer = customerService.getCustomerById(customerId);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName(),
                "Profile found"
        );

        return ResponseEntity.ok(response);
    }





    // Search customers-->name (the admin only)
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(
            @RequestParam("text") String text) { //@RequestParam-->gets the text from the url
        List<Customer> customers = customerService.searchCustomersByName(text);
        List<CustomerResponse> responses = new ArrayList<>();
        for (Customer customer : customers) {
            CustomerResponse response = new CustomerResponse(
                    customer.getId(),
                    customer.getName(),
                    "Customer found"
            );
            responses.add(response);
        }
        log.info("Found {} customers for search {}", customers.size(), text);
        if (customers.isEmpty()) {
            log.warn("No customers found for search {}", text);
        }
        return ResponseEntity.ok(responses);
    }
}


//my note
//logs--> it is a message that recored what6 happen while the application run
//log.info-->normal message
//log.warn-->warning message