package com.reddesk.desk_api.Controller;

import com.reddesk.desk_api.dto.CustomerRequest;
import com.reddesk.desk_api.dto.CustomerResponse;
import com.reddesk.desk_api.dto.FeedbackResponse;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import com.reddesk.desk_api.security.InMemoryUserStore;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping(path = "/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    public static ArrayList<Customer> listOfCustomers = new ArrayList<>();
    private static int nextCustomerId = 1;

    static {
        listOfCustomers.add(new Customer("C001", "Customer One"));
        listOfCustomers.add(new Customer("C002", "Customer Two"));
    }

    private final InMemoryUserStore userStore;

    public CustomerController(InMemoryUserStore userStore) {
        this.userStore = userStore;
    }

    @GetMapping(path = "/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerResponse> getProfile(Authentication authentication) {
        String username = authentication.getName();
        Optional<String> customerIdOpt = userStore.findCustomerIdByUsername(username);

        if (customerIdOpt.isEmpty()) {
            CustomerResponse response = new CustomerResponse(
                    null,
                    "No customer ID associated with user " + username,
                    "error"
            );
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        String customerId = customerIdOpt.get();
        for (Customer customer : listOfCustomers) {
            if (customer.id != null && customer.id.equals(customerId)) {
                CustomerResponse response = new CustomerResponse(
                        customer.name,
                        "Customer profile found",
                        "success"
                ).setCustomerId(customer.id);
                return ResponseEntity.status(HttpStatus.OK).body(response);
            }
        }

        CustomerResponse response = new CustomerResponse(
                null,
                "Customer " + customerId + " not found",
                "error"
        ).setCustomerId(customerId);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @GetMapping
    public ResponseEntity<ArrayList<CustomerResponse>> getAllCustomers() {

        ArrayList<CustomerResponse> responses = new ArrayList<>();

        for (Customer customer : listOfCustomers) {
            responses.add(new CustomerResponse(
                    customer.name,
                    "Customer found",
                    "success"
            ).setCustomerId(customer.id));
        }

        return ResponseEntity.status(HttpStatus.OK).body(responses);
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(@PathVariable String id) {

        for (Customer customer : listOfCustomers) {
            if (customer.id != null && customer.id.equals(id)) {
                CustomerResponse response = new CustomerResponse(
                        customer.name,
                        "Customer found",
                        "success"
                ).setCustomerId(customer.id);

                return ResponseEntity.status(HttpStatus.OK).body(response);
            }
        }

        CustomerResponse response = new CustomerResponse(
                null,
                "Customer not found",
                "error"
        ).setCustomerId(id);

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(
            @RequestBody(required = false) CustomerRequest request) {

        if (request == null || request.name == null || request.name.isBlank()) {

            CustomerResponse response = new CustomerResponse(
                    request == null ? null : request.name,
                    "Customer name is required",
                    "error"
            );

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        String id = "c" + nextCustomerId++;

        Customer customer = new Customer(id, request.name);
        listOfCustomers.add(customer);

        CustomerResponse response = new CustomerResponse(
                customer.name,
                "Customer created",
                "success"
        ).setCustomerId(customer.id);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PutMapping(path = "/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody(required = false) CustomerRequest request) {

        if (request == null || request.name == null || request.name.isBlank()) {

            CustomerResponse response = new CustomerResponse(
                    request == null ? null : request.name,
                    "Customer name is required",
                    "error"
            ).setCustomerId(id);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Customer foundCustomer = null;

        for (Customer customer : listOfCustomers) {
            if (customer.id != null && customer.id.equals(id)) {
                foundCustomer = customer;
                break;
            }
        }

        if (foundCustomer == null) {

            CustomerResponse response = new CustomerResponse(
                    null,
                    "Customer " + id + " not found",
                    "error"
            ).setCustomerId(id);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        foundCustomer.name = request.name;

        CustomerResponse response = new CustomerResponse(
                foundCustomer.name,
                "Customer updated",
                "success"
        ).setCustomerId(foundCustomer.id);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {

        boolean removed = listOfCustomers.removeIf(
                customer -> customer.id != null && customer.id.equals(id)
        );

        if (!removed) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Customer not found"));
        }

        FeedbackController.listOfFeedback.removeIf(
                feedback -> feedback.customerId != null
                        && feedback.customerId.equals(id)
        );

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("message", "Customer " + id + " and their feedback deleted"));

    }

    @GetMapping(path = "/{id}/feedback")
    public ResponseEntity<?> getCustomerFeedback(@PathVariable String id) {

        boolean customerExists = false;

        for (Customer customer : listOfCustomers) {
            if (customer.id != null && customer.id.equals(id)) {
                customerExists = true;
                break;
            }
        }

        if (!customerExists) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Customer " + id + " not found"));
        }

        ArrayList<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : FeedbackController.listOfFeedback) {
            if (feedback.customerId != null && feedback.customerId.equals(id)) {
                responses.add(new FeedbackResponse(
                        feedback.message,
                        feedback.customerId,
                        "success"
                ).setFeedbackId(feedback.id).setType(feedback.type));
            }
        }

        return ResponseEntity.status(HttpStatus.OK).body(responses);
    }
}