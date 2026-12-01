package org.example;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService customerService;
    private final FeedbackService feedbackService;

    public CustomerController(CustomerService customerService, FeedbackService feedbackService) {
        this.customerService = customerService;
        this.feedbackService = feedbackService;
    }

    @GetMapping
    public List<CustomerResponse> getAllCustomers() {
        List<CustomerResponse> result = new ArrayList<>();
        for (Customer c : customerService.getAllCustomers()) {
            result.add(new CustomerResponse(c.getId(), c.getName()).setMessage("Customer exists"));
        }
        return result;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable String id) {
        try {
            Customer c = customerService.getCustomerById(id);
            return ResponseEntity.ok(new CustomerResponse(c.getId(), c.getName()).setMessage("Customer exists"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(id, null).setMessage("Customer with ID " + id + " not found."));
        }
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CustomerRequest req) {
        Customer c = customerService.createCustomer(req.id, req.name);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CustomerResponse(c.getId(), c.getName()).setMessage("Created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable String id, @RequestBody CustomerRequest req) {
        try {
            Customer c = customerService.updateCustomer(id, req.name);
            return ResponseEntity.ok(new CustomerResponse(c.getId(), c.getName()).setMessage("Updated"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CustomerResponse(id, null).setMessage("Customer with ID " + id + " not found."));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {
        try {
            customerService.deleteCustomer(id);
            List<Feedback> allFeedback = feedbackService.getAllFeedbacks();
            for (int i = allFeedback.size() - 1; i >= 0; i--) {
                if (allFeedback.get(i).getCustomerId().equals(id)) {
                    allFeedback.remove(i);
                }
            }
            return ResponseEntity.ok("Successfully deleted customer and their associated feedback.");
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer with ID " + id + " not found.");
        }
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByCustomer(@PathVariable String id) {
        try {
            customerService.getCustomerById(id);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        List<FeedbackResponse> result = new ArrayList<>();
        for (Feedback f : feedbackService.getAllFeedbacks()) {
            if (f.getCustomerId().equals(id)) {
                result.add(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId()).setStatusMessage("Feedback retrieved"));
            }
        }
        return ResponseEntity.ok(result);
    }
}