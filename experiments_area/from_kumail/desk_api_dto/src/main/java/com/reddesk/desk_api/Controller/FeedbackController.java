package com.reddesk.desk_api.Controller;

import com.reddesk.desk_api.dto.FeedbackRequest;
import com.reddesk.desk_api.dto.FeedbackResponse;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Map;

@RestController
@RequestMapping(path = "/feedback")
public class FeedbackController {

    public static ArrayList<Feedback> listOfFeedback = new ArrayList<>();
    private static int nextFeedbackId = 1;

    @GetMapping
    public ResponseEntity<ArrayList<FeedbackResponse>> getAllFeedback() {

        ArrayList<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : listOfFeedback) {
            responses.add(new FeedbackResponse(
                    feedback.message,
                    feedback.customerId,
                    "success"
            ).setFeedbackId(feedback.id));
        }

        return ResponseEntity.ok(responses);
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<FeedbackResponse> getSpecificFeedback(@PathVariable String id) {

        for (Feedback feedback : listOfFeedback) {
            if (feedback.id != null && feedback.id.equals(id)) {

                FeedbackResponse response = new FeedbackResponse(
                        feedback.message,
                        feedback.customerId,
                        "success"
                ).setFeedbackId(feedback.id);

                return ResponseEntity.ok(response);
            }
        }

        FeedbackResponse response = new FeedbackResponse(
                "Feedback not found",
                null,
                "error"
        ).setFeedbackId(id);

        return ResponseEntity.status(404).body(response);
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> registerFeedback(
            @RequestBody FeedbackRequest request) {

        Customer foundCustomer = null;

        for (Customer customer : CustomerController.listOfCustomers) {
            if (customer.id != null
                    && customer.id.equals(request.customerId)) {
                foundCustomer = customer;
                break;
            }
        }

        if (foundCustomer == null) {
            FeedbackResponse response = new FeedbackResponse(
                    "Customer ID does not exist",
                    request.customerId,
                    "error"
            );

            return ResponseEntity.badRequest().body(response);
        }

        String id = "f" + nextFeedbackId++;

        Feedback feedback = new Feedback(
                id,
                request.message,
                request.customerId
        );

        listOfFeedback.add(feedback);

        FeedbackResponse response = new FeedbackResponse(
                feedback.message,
                feedback.customerId,
                "Feedback created"
        ).setFeedbackId(feedback.id);

        return ResponseEntity.status(201).body(response);
    }

    @PutMapping(path = "/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable String id,
            @RequestBody FeedbackRequest request) {

        Feedback foundFeedback = null;

        for (Feedback feedback : listOfFeedback) {
            if (feedback.id != null && feedback.id.equals(id)) {
                foundFeedback = feedback;
                break;
            }
        }

        if (foundFeedback == null) {
            FeedbackResponse response = new FeedbackResponse(
                    "Feedback not found",
                    request.customerId,
                    "error"
            ).setFeedbackId(id);

            return ResponseEntity.status(404).body(response);
        }

        Customer foundCustomer = null;

        for (Customer customer : CustomerController.listOfCustomers) {
            if (customer.id != null
                    && customer.id.equals(request.customerId)) {
                foundCustomer = customer;
                break;
            }
        }

        if (foundCustomer == null) {
            FeedbackResponse response = new FeedbackResponse(
                    "Customer ID does not exist",
                    request.customerId,
                    "error"
            ).setFeedbackId(id);

            return ResponseEntity.badRequest().body(response);
        }

        foundFeedback.message = request.message;
        foundFeedback.customerId = request.customerId;

        FeedbackResponse response = new FeedbackResponse(
                foundFeedback.message,
                foundFeedback.customerId,
                "Feedback updated"
        ).setFeedbackId(foundFeedback.id);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {

        boolean removed = listOfFeedback.removeIf(
                feedback -> feedback.id != null && feedback.id.equals(id)
        );

        if (!removed) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Feedback not found"));
        }

        return ResponseEntity.ok(
                Map.of("message", "Feedback deleted")
        );
    }
}