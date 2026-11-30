package org.example;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final Datastore store;

    public CustomerController(Datastore store) {
        this.store = store;
    }

    @GetMapping
    public List<CustomerResponse> getAllCustomers() {
        return store.getCustomers().stream()
                .map(c -> new CustomerResponse(c.id(), c.name()).setMessage("Customer exists"))
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable String id) {
        Customer customer = store.getCustomers().stream()
                .filter(c -> c.id().equals(id))
                .findFirst()
                .orElse(null);

        if (customer == null) {
            CustomerResponse notFound = new CustomerResponse(id, null)
                    .setMessage("Customer with ID " + id + " not found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }

        CustomerResponse response = new CustomerResponse(customer.id(), customer.name())
                .setMessage("Customer exists");
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CustomerRequest request) {
        Customer customer = new Customer(request.id, request.name);
        store.getCustomers().add(customer);

        CustomerResponse response = new CustomerResponse(customer.id(), customer.name())
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable String id, @RequestBody CustomerRequest incoming) {
        List<Customer> list = store.getCustomers();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id().equals(id)) {
                Customer updated = new Customer(id, incoming.name);
                list.set(i, updated);

                CustomerResponse response = new CustomerResponse(updated.id(), updated.name())
                        .setMessage("Updated");
                return ResponseEntity.ok(response);
            }
        }

        CustomerResponse notFound = new CustomerResponse(id, null)
                .setMessage("Customer with ID " + id + " not found.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {
        boolean removed = store.getCustomers().removeIf(c -> c.id().equals(id));
        if (!removed) {
            return ResponseEntity.status(404).body("Customer with ID " + id + " not found.");
        }
        store.getFeedbackList().removeIf(f -> f.customerId().equals(id));
        return ResponseEntity.ok("Successfully deleted customer and their associated feedback.");
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByCustomer(@PathVariable String id) {
        boolean customerExists = store.getCustomers().stream().anyMatch(c -> c.id().equals(id));
        if (!customerExists) {
            return ResponseEntity.status(404).build();
        }

        List<FeedbackResponse> customerFeedback = store.getFeedbackList().stream()
                .filter(f -> f.customerId().equals(id))
                .map(f -> new FeedbackResponse(f.id(), f.message(), f.customerId())
                        .setStatusMessage("Feedback retrieved"))
                .toList();

        return ResponseEntity.ok(customerFeedback);
    }
}