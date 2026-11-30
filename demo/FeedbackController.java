
package com.EmployeeManagement.demo;
import com.EmployeeManagement.demo.dto.FeedbackRequest;
import com.EmployeeManagement.demo.dto.FeedbackResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private List<Feedback> feedbackList = DataStore.feedbackList;


    // 1. POST - Add feedback
    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestBody FeedbackRequest request) {

        // Check whether the customer exists
        boolean customerExists = DataStore.customers.stream()
                .anyMatch(customer ->
                        customer.getId().equals(request.getCustomerId()));

        if (!customerExists) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        // Create a new feedback ID
        String id = String.valueOf(feedbackList.size() + 1);

        // Convert the request DTO into a Feedback model
        Feedback feedback = new Feedback(
                id,
                request.getMessage(),
                request.getCustomerId()
        );

        feedbackList.add(feedback);

        // Convert the Feedback model into a response DTO
        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getMessage(),
                feedback.getCustomerId()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. GET - Get all feedback
    @GetMapping
    public List<FeedbackResponse> getAllFeedback() {

        return feedbackList.stream()
                .map(feedback -> new FeedbackResponse(
                        feedback.getId(),
                        feedback.getMessage(),
                        feedback.getCustomerId()
                ))
                .toList();
    }
    // 3. GET - Get one feedback
    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedback(@PathVariable String id) {

        Feedback feedback = feedbackList.stream()
                .filter(f -> f.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback not found");
        }

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getMessage(),
                feedback.getCustomerId()
        );

        return ResponseEntity.ok(response);
    }

    // 4. PUT - Update feedback
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody FeedbackRequest request) {

        for (int i = 0; i < feedbackList.size(); i++) {

            if (feedbackList.get(i).getId().equals(id)) {

                // Check whether the customer exists
                boolean customerExists = DataStore.customers.stream()
                        .anyMatch(customer ->
                                customer.getId().equals(request.getCustomerId()));

                if (!customerExists) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body("Customer not found");
                }

                Feedback updatedFeedback = new Feedback(
                        id,
                        request.getMessage(),
                        request.getCustomerId()
                );

                feedbackList.set(i, updatedFeedback);

                FeedbackResponse response = new FeedbackResponse(
                        updatedFeedback.getId(),
                        updatedFeedback.getMessage(),
                        updatedFeedback.getCustomerId()
                );

                return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Feedback not found");
    }

    // 5. DELETE - Delete feedback
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {

        boolean removed = feedbackList.removeIf(
                feedback -> feedback.getId().equals(id)
        );

        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback not found");
        }

        return ResponseEntity.ok("Feedback deleted successfully");
    }
}
