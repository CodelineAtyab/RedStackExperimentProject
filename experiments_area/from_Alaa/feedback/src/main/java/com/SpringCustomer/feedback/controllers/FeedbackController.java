package com.SpringCustomer.feedback.controllers;

import com.SpringCustomer.feedback.dto.FeedbackRequest;
import com.SpringCustomer.feedback.dto.FeedbackResponse;
import com.SpringCustomer.feedback.dto.FeedbackCreateRequest;
import com.SpringCustomer.feedback.models.Customer;
import com.SpringCustomer.feedback.models.Feedback;
import com.SpringCustomer.feedback.services.CustomerService;
import com.SpringCustomer.feedback.services.FeedbackService;
import com.SpringCustomer.feedback.services.UserAccountService;
import com.SpringCustomer.feedback.enums.FeedbackType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

@RestController
@RequestMapping(path = "/feedbacks")
public class FeedbackController {
    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    @Autowired
    FeedbackService feedbackService;

    @Autowired
    CustomerService customerService;

    @Autowired
    UserAccountService userAccountService;


    // Convert Feedback model to response DTO
    private FeedbackResponse toResponse(Feedback feedback, String statusMessage) {
        Customer customer = feedback.getCustomer();
        return new FeedbackResponse(
                feedback.getId(),
                customer == null ? null : customer.getName(),
                feedback.getMessage(),
                null
        ).setStatusMessage(statusMessage).setBelongsToId(customer == null ? null : customer.getId()).setType(feedback.getType());
    }

    //GET all feedback comments
    @GetMapping(path = "/comments")
    public ResponseEntity<List<String>> getAllComments() {
        List<String> comments = feedbackService.getAllComments();
        log.info("Found {} feedback comments", comments.size());
        return ResponseEntity.status(HttpStatus.OK).body(comments);
    }

    //Get feedback by type
    @GetMapping(path = "/type/{type}")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByType(@PathVariable FeedbackType type) {
        List<FeedbackResponse> feedbacks = feedbackService.getFeedbackByType(type)
                .stream()
                .map(feedback -> toResponse(feedback, null))
                .toList();
        log.info("Found {} feedbacks of type {}", feedbacks.size(), type);

        if (feedbacks.isEmpty()) {
            log.warn("No feedback found for type {}", type);
        }

        return ResponseEntity.status(HttpStatus.OK).body(feedbacks);
    }

    //GET feedback by customer name
    @GetMapping(path = "/customer")
    public ResponseEntity<List<FeedbackResponse>> getAllFeedbackBySpecificCustomer(@RequestParam String name) {
        List<FeedbackResponse> feedbacks = feedbackService.getAllFeedbackBySpecificCustomer(name)
                .stream()
                .map(feedback -> toResponse(feedback, null))
                .toList();
        log.info("Customer feedback search returned {} results", feedbacks.size());

        if (feedbacks.isEmpty()) {
            log.warn("No feedback found for customer search");
        }
        return ResponseEntity.status(HttpStatus.OK).body(feedbacks);
    }

    // GET - Get all feedback
    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        List<FeedbackResponse> feedbacks = feedbackService
                .getAllFeedback()
                .stream()
                .map(feedback -> toResponse(feedback, null))
                .toList();
        return ResponseEntity.status(HttpStatus.OK)
                .body(feedbacks);
    }

    // GET - Get specific feedback by ID
    @GetMapping(path = "/{id}")
    public ResponseEntity<FeedbackResponse> getSpecificFeedback(@PathVariable String id) {

        Feedback fetchedFeedback = feedbackService.getSpecificFeedback(id);

        // Check if feedback exists
        if (fetchedFeedback == null) {
            FeedbackResponse response = new FeedbackResponse(id, null, null, null)
                            .setStatusMessage("Feedback not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Convert model to response DTO
        FeedbackResponse response = toResponse(fetchedFeedback, "Feedback found successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // POST - Register new feedback
    @PostMapping
    public ResponseEntity<FeedbackResponse> registerFeedback(
            @RequestHeader(
                    name = "X-Customer-Id",
                    required = false) String customerId,
            @RequestBody(required = false)
            FeedbackCreateRequest request,
            Authentication authentication) {

        // Validate the customer ID header
        if (customerId == null || customerId.isBlank()) {
            FeedbackResponse response = new FeedbackResponse(null, null, null, null)
                            .setStatusMessage("X-Customer-Id header is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Check if the authenticated user is an admin
        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        // Customers can only submit feedback for themselves
        if (!isAdmin) {

            String authenticatedCustomerId =
                    userAccountService.getCustomerId(
                            authentication.getName());

            if (!customerId.equals(authenticatedCustomerId)) {

                FeedbackResponse response =
                        new FeedbackResponse(null, null, null, null)
                                .setStatusMessage(
                                        "You cannot submit feedback for another customer");

                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(response);
            }
        }

        // Check if the customer exists
        Customer customer =
                customerService.getSpecificCustomer(customerId);

        if (customer == null) {

            FeedbackResponse response =
                    new FeedbackResponse(null, null, null, null)
                            .setStatusMessage("Customer does not exist");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        // Validate request body and comment
        if (request == null || request.getComment() == null
                || request.getComment().isBlank()) {

            FeedbackResponse response =
                    new FeedbackResponse(null, null, null, null)
                            .setStatusMessage("Comment is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        // Validate feedback type
        if (request.getType() == null) {

            FeedbackResponse response =
                    new FeedbackResponse(null, null, null, null)
                            .setStatusMessage("Feedback type is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        // Convert request DTO to model
        Feedback feedback = new Feedback(
                request.getComment(),
                request.getType(),
                customer
        );

        // Register feedback using the service
        Feedback registeredFeedback =
                feedbackService.registerFeedback(feedback);

        // Convert model to response DTO
        FeedbackResponse response =
                toResponse(registeredFeedback, "Created");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // PATCH - Update existing feedback
    @PatchMapping(path = "/{id}")
    public ResponseEntity<FeedbackResponse> updateExistingFeedback(
            @PathVariable String id,
            @RequestBody(required = false) FeedbackRequest request) {

        // Validate feedback message
        if (request == null || request.getMessage() == null
                || request.getMessage().isBlank()) {

            FeedbackResponse response =
                    new FeedbackResponse(id, null, null, null)
                            .setStatusMessage(
                                    "Feedback message is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        // Convert request DTO to model
        Feedback incomingFeedbackObj = new Feedback();
        incomingFeedbackObj.setMessage(request.getMessage());

        Feedback updatedFeedback =
                feedbackService.updateExistingFeedback(
                        id, incomingFeedbackObj);

        // Check if feedback exists
        if (updatedFeedback == null) {

            FeedbackResponse response =
                    new FeedbackResponse(id, null, null, null)
                            .setStatusMessage("Feedback not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        // Convert model to response DTO
        FeedbackResponse response = toResponse(
                updatedFeedback, "Feedback updated successfully");

        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    // DELETE - Delete specific feedback
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<String> deleteSpecific(
            @PathVariable String id) {

        Boolean deleted = feedbackService.deleteSpecific(id);

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback not found");
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Feedback deleted successfully");
    }

    // DELETE - Delete all feedback
    @DeleteMapping
    public ResponseEntity<String> deleteAll() {

        feedbackService.deleteAll();

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("All feedback deleted successfully");
    }
}