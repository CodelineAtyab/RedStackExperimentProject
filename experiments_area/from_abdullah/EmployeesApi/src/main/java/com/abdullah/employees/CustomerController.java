package com.abdullah.employees;

import com.abdullah.employees.dto.CustomerRequest;
import com.abdullah.employees.dto.CustomerResponse;
import com.abdullah.employees.service.CustomerService;
import com.abdullah.employees.service.FeedbackService;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.util.List;
import java.util.Map;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private PracticeUsers practiceUsers;

    @ApiResponse(responseCode = "200", description = "The signed-in customer's profile")
    @ApiResponse(responseCode = "401", description = "Missing or invalid Basic credentials",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    @ApiResponse(responseCode = "403", description = "This endpoint requires the CUSTOMER role",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    @ApiResponse(responseCode = "404", description = "The linked customer profile no longer exists",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    @GetMapping("/profile")
    public ResponseEntity<CustomerResponse> getOwnProfile(Authentication authentication) {
        Customer customer = practiceUsers.customerKeyFor(authentication.getName())
                .flatMap(customerService::findPracticeCustomer)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No customer profile is linked to this account"));

        return ResponseEntity.ok(new CustomerResponse(customer.id, customer.name));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody(required = false) CustomerRequest request) {
        if (request == null || request.name == null || request.name.isBlank()) {
            return ResponseEntity.badRequest().body(
                    new CustomerResponse(null, null).setMessage("name is required"));
        }

        Customer customer = new Customer();

        customer.name = request.name;

        Customer saved = customerService.addCustomer(customer);
        CustomerResponse response = new CustomerResponse(saved.id, saved.name)
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Customer>> searchCustomers(@RequestParam("text") String text) {
        if (text.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        List<Customer> customers = customerService.searchCustomers(text);
        log.info("Customer name search returned {} results", customers.size());
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable("id") String id) {
        Customer customer = customerService.findCustomer(id).orElse(null);
        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new CustomerResponse(null, null).setMessage(customerNotFound(id)));
        }

        return ResponseEntity.ok(new CustomerResponse(customer.id, customer.name)
                .setMessage("Customer exists"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable("id") String id,
            @RequestBody(required = false) CustomerRequest request) {
        if (request == null || request.name == null || request.name.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "name is required"));
        }
        if (!customerService.customerExists(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", customerNotFound(id)));
        }

        Customer customer = new Customer();
        customer.name = request.name;
        return ResponseEntity.ok(customerService.updateCustomer(id, customer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteCustomer(@PathVariable("id") String id) {
        if (!customerService.customerExists(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", customerNotFound(id)));
        }

        return ResponseEntity.accepted().body(feedbackService.deleteCustomer(id));
    }

    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getCustomerFeedback(@PathVariable("id") String id) {
        if (!customerService.customerExists(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", customerNotFound(id)));
        }

        return ResponseEntity.ok(feedbackService.getCustomerFeedback(id));
    }

    private String customerNotFound(String id) {
        return "Customer " + id + " not found";
    }
}
