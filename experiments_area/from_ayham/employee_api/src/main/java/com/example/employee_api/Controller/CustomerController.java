package com.example.employee_api.Controller;

import java.util.List;

import com.example.employee_api.Exceptions.CustomerNotFoundException;
import com.example.employee_api.Model.Customer;
import com.example.employee_api.Model.Feedback;
import com.example.employee_api.Service.CustomerService;
import com.example.employee_api.Service.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.status(HttpStatus.OK).body(customerService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getSpecificCustomer(@PathVariable String id) {
        return ResponseEntity.status(HttpStatus.OK).body(customerService.findById(id));
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<List<Feedback>> getCustomerFeedback(@PathVariable String id) {
        customerService.findById(id);
        return ResponseEntity.status(HttpStatus.OK).body(feedbackService.findByCustomerId(id));
    }

    @PostMapping
    public ResponseEntity<?> registerCustomer(@RequestBody(required = false) Customer incomingCustomer) {
        if (incomingCustomer == null || incomingCustomer.name == null || incomingCustomer.name.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Customer name is required.");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.create(incomingCustomer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable String id,
            @RequestBody(required = false) Customer incomingCustomer) {
        customerService.findById(id);
        if (incomingCustomer == null || incomingCustomer.name == null || incomingCustomer.name.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Customer name is required.");
        }

        return ResponseEntity.status(HttpStatus.OK).body(customerService.update(id, incomingCustomer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String id) {
        customerService.findById(id);
        customerService.delete(id);
        feedbackService.deleteByCustomerId(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Customer with ID " + id + " has been deleted.");
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<String> handleCustomerNotFound(CustomerNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }
}
