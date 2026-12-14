package org.example.controllers;

import java.util.List;
import java.util.Optional;

import org.example.Customer;
import org.example.Feedback;
import org.example.request.CustomerRequest;
import org.example.response.CustomerResponse;
import org.example.services.CustomerService;
import org.example.services.FeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.example.security.AppUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    private int nextId = 3;   // the server creates ids, the client cannot send one

    // 200, also when the list is empty
    @GetMapping
    public ResponseEntity<List<Customer>> getAll() {
        return ResponseEntity.ok(customerService.getAll());
    }

    // 200, or 404 when the id in the path does not exist
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getOne(@PathVariable String id) {
        Optional<Customer> found = customerService.getOne(id);
        if (found.isPresent()) {
            Customer customer = found.get();
            CustomerResponse response = new CustomerResponse(customer.getId(), customer.getName())
                    .setMessage("Customer exists");
            return ResponseEntity.ok(response);
        }
        CustomerResponse notFound = new CustomerResponse(null, null)
                .setMessage("Customer " + id + " not found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
    }

    // 201, or 400 when name is missing or blank
    @PostMapping
    public ResponseEntity<CustomerResponse> create(@RequestBody CustomerRequest request) {
        if (isBlank(request.getName())) {
            CustomerResponse bad = new CustomerResponse(null, null)
                    .setMessage("name is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(bad);
        }

        // request DTO -> model, by hand
        Customer customer = new Customer("c" + nextId++, request.getName());
        Customer created = customerService.create(customer);

        // model -> response DTO, by hand
        CustomerResponse response = new CustomerResponse(created.getId(), created.getName())
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 200, also when the list is empty
    @GetMapping("/search")
    public ResponseEntity<List<Customer>> search(@RequestParam String text) {
        List<Customer> result = customerService.search(text);
        log.info("GET /customers/search?text={} - returned {} customers", text, result.size());
        if (result.isEmpty()) {
            log.warn("GET /customers/search?text={} - no customers matched", text);
        }
        return ResponseEntity.ok(result);
    }

    // 200 with the list (maybe empty), or 404 when the customer id in the path does not exist
    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getFeedbackOfCustomer(@PathVariable String id) {
        if (customerService.getOne(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer " + id + " not found");
        }
        List<Feedback> result = feedbackService.getByCustomerId(id);
        return ResponseEntity.ok(result);
    }

    // 200, or 400 when name is blank (checked first), or 404 when the id in the path does not exist
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> update(@PathVariable String id, @RequestBody CustomerRequest request) {
        if (isBlank(request.getName())) {
            CustomerResponse bad = new CustomerResponse(null, null)
                    .setMessage("name is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(bad);
        }
        Optional<Customer> result = customerService.update(id, new Customer(null, request.getName()));
        if (result.isPresent()) {
            Customer updated = result.get();
            CustomerResponse response = new CustomerResponse(updated.getId(), updated.getName())
                    .setMessage("Updated");
            return ResponseEntity.ok(response);
        }
        return notFound(id);
    }

    // 202 Accepted, or 404 when the id in the path does not exist
    @DeleteMapping("/{id}")
    public ResponseEntity<CustomerResponse> deleteOne(@PathVariable String id) {
        if (customerService.deleteOne(id)) {
            CustomerResponse response = new CustomerResponse(id, null)
                    .setMessage("Customer " + id + " deleted");
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        }
        return notFound(id);
    }

    private ResponseEntity<CustomerResponse> notFound(String id) {
        CustomerResponse notFound = new CustomerResponse(null, null)
                .setMessage("Customer " + id + " not found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
    }
    // The logged-in CUSTOMER gets only their own customer. The caller sends NO id:
    // the customer id comes from the stored user (AppUser) that Spring Security gives me.
    // 200, or 404 if that customer no longer exists. ADMIN and MAINTAINER get 403 from @PreAuthorize.
    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    // the ( hidden = true ) was just used for the previous task for swagger annotation
    //that hides the auto-injected principal from generated API docs, that doesnt affect the security logic.
    public ResponseEntity<CustomerResponse> profile(@AuthenticationPrincipal AppUser user) {
        String customerId = user.getCustomerId();
        Optional<Customer> found = customerService.getOne(customerId);
        if (found.isPresent()) {
            Customer customer = found.get();
            CustomerResponse response = new CustomerResponse(customer.getId(), customer.getName())
                    .setMessage("Your profile");
            return ResponseEntity.ok(response);
        }
        return notFound(customerId);
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}