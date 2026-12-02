package com.reddesk.desk_api.Controller;

import com.reddesk.desk_api.dto.FeedbackRequest;
import com.reddesk.desk_api.dto.FeedbackResponse;
import com.reddesk.desk_api.enums.FeedbackType;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Map;

@RestController
@RequestMapping(path = {"/feedback", "/feedbacks"})
public class FeedbackController {

    public static ArrayList<Feedback> listOfFeedback = new ArrayList<>();
    private static int nextFeedbackId = 1;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<ArrayList<FeedbackResponse>> getAllFeedback() {

        ArrayList<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : listOfFeedback) {
            responses.add(new FeedbackResponse(
                    feedback.message,
                    feedback.customerId,
                    "success"
            ).setFeedbackId(feedback.id).setType(feedback.type));
        }

        return ResponseEntity.status(HttpStatus.OK).body(responses);
    }

    @GetMapping(path = "/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<FeedbackResponse> getSpecificFeedback(@PathVariable String id) {

        for (Feedback feedback : listOfFeedback) {
            if (feedback.id != null && feedback.id.equals(id)) {

                FeedbackResponse response = new FeedbackResponse(
                        feedback.message,
                        feedback.customerId,
                        "success"
                ).setFeedbackId(feedback.id).setType(feedback.type);

                return ResponseEntity.status(HttpStatus.OK).body(response);
            }
        }

        FeedbackResponse response = new FeedbackResponse(
                "Feedback not found",
                null,
                "error"
        ).setFeedbackId(id);

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<FeedbackResponse> registerFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody(required = false) FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {

            FeedbackResponse response = new FeedbackResponse(
                    "X-Customer-Id header is required",
                    null,
                    "error"
            );

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (request == null || request.message == null || request.message.isBlank()) {

            FeedbackResponse response = new FeedbackResponse(
                    "Feedback message is required",
                    customerId,
                    "error"
            );

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (request.type == null) {

            FeedbackResponse response = new FeedbackResponse(
                    "Feedback type is required (PRAISE, COMPLAIN, SUGGESTION)",
                    customerId,
                    "error"
            );

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Customer foundCustomer = null;

        for (Customer customer : CustomerController.listOfCustomers) {
            if (customer.id != null
                    && customer.id.equalsIgnoreCase(customerId)) {
                foundCustomer = customer;
                break;
            }
        }

        if (foundCustomer == null) {

            FeedbackResponse response = new FeedbackResponse(
                    "Customer " + customerId + " does not exist",
                    customerId,
                    "error"
            );

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        String id = "f" + nextFeedbackId++;

        Feedback feedback = new Feedback(
                id,
                request.message,
                request.type,
                foundCustomer.id
        );

        listOfFeedback.add(feedback);

        FeedbackResponse response = new FeedbackResponse(
                feedback.message,
                feedback.customerId,
                "success"
        ).setFeedbackId(feedback.id).setType(feedback.type);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(path = "/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable String id,
            @RequestBody(required = false) FeedbackRequest request) {

        if (request == null || request.message == null || request.message.isBlank()) {

            FeedbackResponse response = new FeedbackResponse(
                    "Feedback message is required",
                    null,
                    "error"
            ).setFeedbackId(id);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Feedback foundFeedback = null;

        for (Feedback feedback : listOfFeedback) {
            if (feedback.id != null && feedback.id.equals(id)) {
                foundFeedback = feedback;
                break;
            }
        }

        if (foundFeedback == null) {

            FeedbackResponse response = new FeedbackResponse(
                    "Feedback " + id + " not found",
                    null,
                    "error"
            ).setFeedbackId(id);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        foundFeedback.message = request.message;
        if (request.type != null) {
            foundFeedback.type = request.type;
        }

        FeedbackResponse response = new FeedbackResponse(
                foundFeedback.message,
                foundFeedback.customerId,
                "success"
        ).setFeedbackId(foundFeedback.id).setType(foundFeedback.type);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping(path = "/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {

        boolean removed = listOfFeedback.removeIf(
                feedback -> feedback.id != null && feedback.id.equals(id)
        );

        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Feedback " + id + " not found"));
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("message", "Feedback " + id + " deleted"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<FeedbackResponse> handleInvalidJson(HttpMessageNotReadableException ex) {
        FeedbackResponse response = new FeedbackResponse(
                "Invalid request body or feedback type. Allowed types: PRAISE, COMPLAIN, SUGGESTION",
                null,
                "error"
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}