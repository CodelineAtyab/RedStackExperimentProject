package com.redstack.employees;

import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    static List<Feedback> feedbacks = new ArrayList<>();

    @PostMapping
    public ResponseEntity<?> addFeedback(@RequestBody Feedback feedback) {

        if (feedback.getId() == null || feedback.getCustomerId() == null) {
            return new ResponseEntity<>(
                    java.util.Map.of("message", "Feedback ID and Customer ID are required"),
                    HttpStatus.BAD_REQUEST);
        }

        for (Customer customer : CustomerController.customers) {

            if (Objects.equals(customer.getId(), feedback.getCustomerId())) {

                feedbacks.add(feedback);

                return new ResponseEntity<>(feedback, HttpStatus.CREATED);
            }
        }

        return new ResponseEntity<>(
                java.util.Map.of("message", "Customer not found"),
                HttpStatus.NOT_FOUND);
    }

    @GetMapping
    public List<Feedback> getAllFeedback() {
        return feedbacks;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedback(@PathVariable String id) {

        for (Feedback feedback : feedbacks) {

            if (Objects.equals(feedback.getId(), id)) {

                return new ResponseEntity<>(feedback, HttpStatus.OK);
            }
        }

        return new ResponseEntity<>(
                java.util.Map.of("message", "Feedback not found"),
                HttpStatus.NOT_FOUND);
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody Feedback updatedFeedback) {

        for (Feedback feedback : feedbacks) {

            if (Objects.equals(feedback.getId(), id)) {

                for (Customer customer : CustomerController.customers) {

                    if (Objects.equals(customer.getId(), updatedFeedback.getCustomerId())) {

                        feedback.setMessage(updatedFeedback.getMessage());
                        feedback.setCustomerId(updatedFeedback.getCustomerId());

                        return new ResponseEntity<>(feedback, HttpStatus.OK);
                    }
                }

                return new ResponseEntity<>(
                        java.util.Map.of("message", "Customer not found"),
                        HttpStatus.NOT_FOUND);
            }
        }

        return new ResponseEntity<>(
                java.util.Map.of("message", "Feedback not found"),
                HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {

        for (int i = 0; i < feedbacks.size(); i++) {

            if (Objects.equals(feedbacks.get(i).getId(), id)) {

                feedbacks.remove(i);

                return new ResponseEntity<>(
                        java.util.Map.of("message", "Feedback deleted successfully"),
                        HttpStatus.OK);
            }
        }

        return new ResponseEntity<>(
                java.util.Map.of("message", "Feedback not found"),
                HttpStatus.NOT_FOUND);
    }
}

