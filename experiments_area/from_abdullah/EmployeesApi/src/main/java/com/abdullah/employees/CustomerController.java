package com.abdullah.employees;

import com.abdullah.employees.dto.CustomerRequest;
import com.abdullah.employees.dto.CustomerResponse;
import com.abdullah.employees.service.CustomerService;
import com.abdullah.employees.service.FeedbackService;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody CustomerRequest request) {

        Customer customer = new Customer();
        customer.id = UUID.randomUUID().toString();
        customer.name = request.name;

        Customer saved = customerService.addCustomer(customer);
        CustomerResponse response = new CustomerResponse(saved.id, saved.name)
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ArrayList<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable("id") String id) {

        try {
            Customer customer = customerService.getCustomer(id);
            CustomerResponse response = new CustomerResponse(customer.id, customer.name)
                    .setMessage("Customer exists");
            return ResponseEntity.ok(response);
        } catch (ResponseStatusException exception) {
            CustomerResponse response = new CustomerResponse(null, null)
                    .setMessage(exception.getReason());
            return ResponseEntity.status(exception.getStatusCode()).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable("id") String id,
            @RequestBody Customer customer) {

        return ResponseEntity.ok(
                customerService.updateCustomer(id, customer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteCustomer(
            @PathVariable("id") String id) {

        return ResponseEntity.ok(feedbackService.deleteCustomer(id));
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<ArrayList<Feedback>> getCustomerFeedback(
            @PathVariable("id") String id) {

        return ResponseEntity.ok(
                feedbackService.getCustomerFeedback(id));
    }
}
