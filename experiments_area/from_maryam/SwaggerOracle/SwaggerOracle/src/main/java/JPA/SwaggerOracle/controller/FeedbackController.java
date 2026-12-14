
package JPA.SwaggerOracle.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import JPA.SwaggerOracle.model.Customer;
import JPA.SwaggerOracle.model.Feedback;
import JPA.SwaggerOracle.service.CustomerService;
import JPA.SwaggerOracle.service.FeedbackService;
import JPA.SwaggerOracle.dto.FeedbackRequest;
import JPA.SwaggerOracle.dto.FeedbackResponse;

import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/feedbacks")
public class
FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private CustomerService customerService;

    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @PostMapping
    public ResponseEntity<?> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false)
            String customerId,
            @RequestBody FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("X-Customer-Id header is required");
        }

        if (request == null || request.getComment() == null
                || request.getComment().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("comment is required");
        }

        if (request.getType() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("type is required");
        }

        Customer customer = customerService.getCustomer(customerId);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("customer " + customerId + " does not exist");
        }

        Feedback feedback = new Feedback(
                request.getComment(),
                customer,
                request.getType()
        );

        Feedback newFeedback = feedbackService.addFeedback(feedback);

        FeedbackResponse response = new FeedbackResponse(
                newFeedback.getId(),
                newFeedback.getComment(),
                newFeedback.getCustomer().getId(),
                newFeedback.getType()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {

        List<FeedbackResponse> responseList = new ArrayList<>();

        for (Feedback feedback : feedbackService.getAllFeedback()) {
            FeedbackResponse response = new FeedbackResponse(
                    feedback.getId(),
                    feedback.getComment(),
                    feedback.getCustomer().getId(),
                    feedback.getType()
            );

            responseList.add(response);
        }

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedback(@PathVariable String id) {

        Feedback foundFeedback = feedbackService.getFeedback(id);

        if (foundFeedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("feedback " + id + " not found");
        }

        FeedbackResponse response = new FeedbackResponse(
                foundFeedback.getId(),
                foundFeedback.getComment(),
                foundFeedback.getCustomer().getId(),
                foundFeedback.getType()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody FeedbackRequest request) {

        Feedback foundFeedback = feedbackService.getFeedback(id);

        if (foundFeedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("feedback " + id + " not found");
        }

        if (request == null || request.getComment() == null
                || request.getComment().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("comment is required");
        }

        if (request.getType() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("type is required");
        }

        Feedback updatedFeedback = feedbackService.updateFeedback(
                id,
                new Feedback(
                        request.getComment(),
                        foundFeedback.getCustomer(),
                        request.getType()
                )
        );

        FeedbackResponse response = new FeedbackResponse(
                updatedFeedback.getId(),
                updatedFeedback.getComment(),
                updatedFeedback.getCustomer().getId(),
                updatedFeedback.getType()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {

        boolean deleted = feedbackService.deleteFeedback(id);

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("feedback " + id + " not found");
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("feedback " + id + " deleted");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping
    public ResponseEntity<?> deleteAllFeedback() {

        feedbackService.deleteAllFeedback();

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("all feedback deleted");
    }
}
