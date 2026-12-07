package com.redstack.employees;

import java.util.Map;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    static List<Customer> customers = new ArrayList<>();

    // POST - Add customer
    @PostMapping
    public ResponseEntity<?> addCustomer(@RequestBody Customer customer) {

        if (customer.getId() == null) {
            return new ResponseEntity<>(
                    Map.of("message", "Customer ID is required"),
                    HttpStatus.BAD_REQUEST);
        }

        customers.add(customer);

        return new ResponseEntity<>(customer, HttpStatus.CREATED);
    }

    // GET all customers
    @GetMapping
    public List<Customer> getAllCustomers() {
        return customers;
    }

    // GET customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomer(@PathVariable String id) {

        for (Customer customer : customers) {

            if (Objects.equals(customer.getId(), id)) {
                return new ResponseEntity<>(customer, HttpStatus.OK);
            }
        }

        return new ResponseEntity<>(
                Map.of("message", "Customer not found"),
                HttpStatus.NOT_FOUND);
    }

    // PUT - Update customer
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable String id,
            @RequestBody Customer updatedCustomer) {

        for (Customer customer : customers) {

            if (Objects.equals(customer.getId(), id)) {

                customer.setName(updatedCustomer.getName());

                return new ResponseEntity<>(customer, HttpStatus.OK);
            }
        }

        return new ResponseEntity<>(
                Map.of("message", "Customer not found"),
                HttpStatus.NOT_FOUND);
    }

    // DELETE - Delete customer
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {

        for (int i = 0; i < customers.size(); i++) {

            if (Objects.equals(customers.get(i).getId(), id)) {

                customers.remove(i);

                // Delete feedback belonging to this customer
                for (int j = FeedbackController.feedbacks.size() - 1; j >= 0; j--) {

                    if (Objects.equals(
                            FeedbackController.feedbacks.get(j).getCustomerId(), id)) {

                        FeedbackController.feedbacks.remove(j);
                    }
                }

                return new ResponseEntity<>(
                        Map.of("message", "Customer deleted successfully"),
                        HttpStatus.OK);
            }
        }

        return new ResponseEntity<>(
                Map.of("message", "Customer not found"),
                HttpStatus.NOT_FOUND);
    }

    // GET feedback of one customer
    @GetMapping("/{id}/feedback")
    public ResponseEntity<?> getCustomerFeedback(@PathVariable String id) {

        boolean found = false;

        for (Customer customer : customers) {

            if (Objects.equals(customer.getId(), id)) {
                found = true;
                break;
            }
        }

        if (!found) {
            return new ResponseEntity<>(
                    Map.of("message", "Customer not found"),
                    HttpStatus.NOT_FOUND);
        }

        List<Feedback> customerFeedback = new ArrayList<>();

        for (Feedback feedback : FeedbackController.feedbacks) {

            if (Objects.equals(feedback.getCustomerId(), id)) {
                customerFeedback.add(feedback);
            }
        }

        return new ResponseEntity<>(customerFeedback, HttpStatus.OK);
    }
}