
package com.example.empapi.controller;

import com.example.empapi.dto.CustomerRequest;
import com.example.empapi.dto.CustomerResponse;
import com.example.empapi.model.Customer;
import com.example.empapi.service.CustomerService;
import com.example.empapi.service.UserAccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {
    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    private final CustomerService customerService;
    private final UserAccountService userAccountService;

    public CustomerController(CustomerService customerService, UserAccountService userAccountService) {
        this.customerService = customerService;
        this.userAccountService = userAccountService;
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerResponse> getProfile(Authentication authentication) {
        String customerCode = userAccountService.getCustomerId(authentication.getName());
        Customer customer = customerService.findByCode(customerCode);
        if (customer == null) {
            log.warn("No customer profile found for user {}", authentication.getName());
            CustomerResponse notFound = new CustomerResponse(customerCode, null)
                    .setMessage("No customer profile found for " + authentication.getName());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }
        CustomerResponse response = new CustomerResponse(customer.getId(), customer.getName())
                .setMessage("Your profile");
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> responses = customerService.findAll().stream()
                .map((customer) -> new CustomerResponse(customer.getId(), customer.getName()))
                .toList();
        log.info("GET /customers - returned {} customers", responses.size());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(@RequestParam("text") String text) {
        List<CustomerResponse> responses = customerService.searchByName(text).stream()
                .map(customer -> new CustomerResponse(customer.getId(), customer.getName()))
                .toList();
        if (responses.isEmpty()) {
            log.warn("GET /customers/search - no customer found for text '{}'", text);
        } else {
            log.info("GET /customers/search - found {} customers for text '{}'", responses.size(), text);
        }
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(@PathVariable String id) {
        Customer customer = customerService.findById(id);
        if (customer == null) {
            log.warn("GET /customers/{} - customer not found", id);
            CustomerResponse notFound = new CustomerResponse(id, null)
                    .setMessage("Customer " + id + " not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }
        CustomerResponse response = new CustomerResponse(customer.getId(), customer.getName())
                .setMessage("Customer exists");
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(@RequestBody CustomerRequest request) {
        if (request.name == null || request.name.isBlank()) {
            CustomerResponse badRequest = new CustomerResponse(null, null)
                    .setMessage("name is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }

        Customer customer = new Customer(request.name);
        Customer saved = customerService.create(customer);
        log.info("POST /customers - created customer {}", saved.getId());

        CustomerResponse response = new CustomerResponse(saved.getId(), saved.getName())
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable String id,
                                                           @RequestBody CustomerRequest request) {
        if (request.name == null || request.name.isBlank()) {
            CustomerResponse badRequest = new CustomerResponse(id, null)
                    .setMessage("name is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }
        if (customerService.findById(id) == null) {
            log.warn("PATCH /customers/{} - customer not found", id);
            CustomerResponse notFound = new CustomerResponse(id, null)
                    .setMessage("Customer " + id + " not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }

        Customer updated = customerService.update(id, request.name);
        CustomerResponse response = new CustomerResponse(updated.getId(), updated.getName())
                .setMessage("Updated");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {
        if (customerService.findById(id) == null) {
            log.warn("DELETE /customers/{} - customer not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer " + id + " not found");
        }
        customerService.delete(id);
        log.info("DELETE /customers/{} - customer deleted", id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Customer " + id + " deleted");
    }

    @DeleteMapping
    public ResponseEntity<String> deleteAllCustomers() {
        customerService.deleteAll();
        log.info("DELETE /customers - all customers deleted");
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("All customers deleted");
    }
}
