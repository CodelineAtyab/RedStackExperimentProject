package org.example.controllers;

import java.util.List;
import java.util.Optional;

import org.example.Customer;
import org.example.Feedback;
import org.example.request.CustomerRequest;
import org.example.response.CustomerResponse;
import org.example.services.CustomerService;
import org.example.services.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    private int nextId = 1;   // the server creates ids, the client cannot send one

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

    // 200 with the list (maybe empty), or 404 when the customer id in the path does not exist
    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getFeedbackOfCustomer(@PathVariable String id) {
        if (customerService.getOne(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer " + id + " not found");
        }
        List<Feedback> result = feedbackService.getByCustomerId(id);
        return ResponseEntity.ok(result);
    }

    // TODO: PUT /customers/{id} (200 / 400 / 404) and DELETE /customers/{id} (202 / 404)

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}