package org.example;

import org.example.dto.CustomerRequest;
import org.example.dto.CustomerResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final InMemoryStore store;

    public CustomerController(InMemoryStore store) {
        this.store = store;
    }

    // GET all customers
    @GetMapping
    public List<Customer> getAll() {
        return store.customers;
    }

    // GET customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getOne(
            @PathVariable String id) {

        for (Customer customer : store.customers) {

            if (id.equals(customer.id)) {

                CustomerResponse response =
                        new CustomerResponse(customer.id, customer.name)
                                .setMessage("Customer exists");

                return ResponseEntity.ok(response);
            }
        }

        CustomerResponse response =
                new CustomerResponse(id, null)
                        .setMessage("Customer not found");

        return ResponseEntity.status(404).body(response);
    }

    // POST create customer
    @PostMapping
    public ResponseEntity<CustomerResponse> create(
            @RequestBody CustomerRequest request) {

        String id = UUID.randomUUID().toString();

        Customer customer = new Customer(id, request.name);

        store.customers.add(customer);

        CustomerResponse response =
                new CustomerResponse(customer.id, customer.name)
                        .setMessage("Customer created");

        return ResponseEntity.status(201).body(response);
    }

    // PUT update customer
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable String id,
            @RequestBody Customer replacement) {

        for (int i = 0; i < store.customers.size(); i++) {

            if (id.equals(store.customers.get(i).id)) {

                replacement.id = id;
                store.customers.set(i, replacement);

                return ResponseEntity.ok(replacement);
            }
        }

        return notFound(id);
    }

    // DELETE customer
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {

        boolean removed =
                store.customers.removeIf(c -> id.equals(c.id));

        if (!removed) {
            return notFound(id);
        }

        store.feedback.removeIf(f -> id.equals(f.customerId));

        return ResponseEntity.ok(
                Map.of("message",
                        "Customer " + id + " and their feedback removed")
        );
    }

    // GET feedback for a customer
    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getFeedbackForCustomer(
            @PathVariable String id) {

        boolean exists = store.customers.stream()
                .anyMatch(c -> id.equals(c.id));

        if (!exists) {
            return notFound(id);
        }

        List<Feedback> result = new ArrayList<>();

        for (Feedback item : store.feedback) {

            if (id.equals(item.customerId)) {
                result.add(item);
            }
        }

        return ResponseEntity.ok(result);
    }

    private ResponseEntity<Map<String, String>> notFound(String id) {

        return ResponseEntity.status(404).body(
                Map.of("message",
                        "Customer with id " + id + " not found")
        );
    }
}