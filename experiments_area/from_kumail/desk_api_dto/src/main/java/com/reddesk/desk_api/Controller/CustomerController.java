package com.reddesk.desk_api.Controller;

import com.reddesk.desk_api.dto.CustomerRequest;
import com.reddesk.desk_api.dto.CustomerResponse;
import com.reddesk.desk_api.dto.FeedbackResponse;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Map;

@RestController
@RequestMapping(path = "/customers")
public class CustomerController {

    public static ArrayList<Customer> listOfCustomers = new ArrayList<>();
    private static int nextCustomerId = 1;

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

        return ResponseEntity.ok(responses);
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

                return ResponseEntity.ok(response);
            }
        }

        CustomerResponse response = new CustomerResponse(
                null,
                "Customer not found",
                "error"
        ).setCustomerId(id);

        return ResponseEntity.status(404).body(response);
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> registerCustomer(
            @RequestBody CustomerRequest request) {

        String id = "c" + nextCustomerId++;

        Customer customer = new Customer(id, request.name);
        listOfCustomers.add(customer);

        CustomerResponse response = new CustomerResponse(
                customer.name,
                "Customer created",
                "success"
        ).setCustomerId(customer.id);

        return ResponseEntity.status(201).body(response);
    }

    @PutMapping(path = "/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody CustomerRequest request) {

        for (Customer customer : listOfCustomers) {
            if (customer.id != null && customer.id.equals(id)) {

                customer.name = request.name;

                CustomerResponse response = new CustomerResponse(
                        customer.name,
                        "Customer updated",
                        "success"
                ).setCustomerId(customer.id);

                return ResponseEntity.ok(response);
            }
        }

        CustomerResponse response = new CustomerResponse(
                null,
                "Customer not found",
                "error"
        ).setCustomerId(id);

        return ResponseEntity.status(404).body(response);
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

        return ResponseEntity.ok(
                Map.of("message", "Customer and their feedback deleted")
        );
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
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Customer not found"));
        }

        ArrayList<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : FeedbackController.listOfFeedback) {
            if (feedback.customerId != null && feedback.customerId.equals(id)) {
                responses.add(new FeedbackResponse(
                        feedback.message,
                        feedback.customerId,
                        "success"
                ).setFeedbackId(feedback.id));
            }
        }

        return ResponseEntity.ok(responses);
    }
}