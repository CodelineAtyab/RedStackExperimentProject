package com.example.employee_api.Controller;

import java.util.List;
import java.util.Map;

import com.example.employee_api.Exceptions.CustomerNotFoundException;
import com.example.employee_api.Model.Customer;
import com.example.employee_api.Model.Feedback;
import com.example.employee_api.Service.CustomerService;
import com.example.employee_api.Service.FeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {
    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    private final CustomerService customerService;
    private final FeedbackService feedbackService;
    private final Map<String, String> customerIdsByUsername;

    public CustomerController(
            CustomerService customerService,
            FeedbackService feedbackService,
            @Qualifier("customerIdsByUsername") Map<String, String> customerIdsByUsername) {
        this.customerService = customerService;
        this.feedbackService = feedbackService;
        this.customerIdsByUsername = customerIdsByUsername;
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        String customerId = customerIdsByUsername.get(authentication.getName());
        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer profile not found.");
        }

        return ResponseEntity.status(HttpStatus.OK).body(customerService.findById(customerId));
    }

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.status(HttpStatus.OK).body(customerService.getAll());
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchCustomersByName(@RequestParam String text) {
        if (text.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Search text is required.");
        }
        List<Customer> customers = customerService.searchByName(text);
        log.info("Found {} customers matching search text {}", customers.size(), text);
        if (customers.isEmpty()) {
            log.warn("No customers found matching search text {}", text);
        }
        return ResponseEntity.status(HttpStatus.OK).body(customers);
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

        incomingCustomer.id = null;
        incomingCustomer.profileUsername = null;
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
        feedbackService.deleteByCustomerId(id);
        customerService.delete(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Customer with ID " + id + " has been deleted.");
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<String> handleCustomerNotFound(CustomerNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }
}
