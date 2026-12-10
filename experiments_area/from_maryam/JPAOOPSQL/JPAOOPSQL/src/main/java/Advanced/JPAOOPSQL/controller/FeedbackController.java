
package Advanced.JPAOOPSQL.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import Advanced.JPAOOPSQL.model.Customer;
import Advanced.JPAOOPSQL.model.Feedback;
import Advanced.JPAOOPSQL.service.CustomerService;
import Advanced.JPAOOPSQL.service.FeedbackService;
import Advanced.JPAOOPSQL.dto.FeedbackRequest;
import Advanced.JPAOOPSQL.dto.FeedbackResponse;
import Advanced.JPAOOPSQL.enums.FeedbackType;

import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    private static final Logger logger = LoggerFactory.getLogger(FeedbackController.class);

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private CustomerService customerService;

    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @PostMapping
    public ResponseEntity<?> addFeedback(

            // the header is optional. If it is missing, Spring will not reject the request immediately.
            // if required is true, Spring returns an error before executing the method when the header is missing.
            @RequestHeader(value = "X-Customer-Id", required = false)
            String customerId,
            @RequestBody FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {
            logger.warn("Cannot add feedback because X-Customer-Id header is missing");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("X-Customer-Id header is required");
        }

        if (request == null || request.getComment() == null
                || request.getComment().isBlank()) {
            logger.warn("Cannot add feedback because comment is missing");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("comment is required");
        }

        if (request.getType() == null) {
            logger.warn("Cannot add feedback because type is missing");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("type is required");
        }

        Customer customer = customerService.getCustomer(customerId);

        if (customer == null) {
            logger.warn("Cannot add feedback. Customer not found with ID: {}", customerId);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("customer " + customerId + " does not exist");
        }

        Feedback feedback = new Feedback(
                request.getComment(),
                customer,
                request.getType()
        );

        Feedback newFeedback = feedbackService.addFeedback(feedback);

        logger.info("Feedback added successfully with ID: {}", newFeedback.getId());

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

        logger.info("Getting all feedback records");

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
            logger.warn("Feedback not found with ID: {}", id);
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
            logger.warn("Cannot update feedback. ID not found: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("feedback " + id + " not found");
        }

        if (request == null || request.getComment() == null
                || request.getComment().isBlank()) {
            logger.warn("Cannot update feedback because comment is missing");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("comment is required");
        }

        if (request.getType() == null) {
            logger.warn("Cannot update feedback because type is missing");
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

        logger.info("Feedback updated successfully with ID: {}", id);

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
            logger.warn("Cannot delete feedback. ID not found: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("feedback " + id + " not found");
        }

        logger.info("Feedback deleted successfully with ID: {}", id);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("feedback " + id + " deleted");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping
    public ResponseEntity<?> deleteAllFeedback() {

        feedbackService.deleteAllFeedback();

        logger.info("All feedback records deleted");

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("all feedback deleted");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    @GetMapping("/type/{type}")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByType(
            @PathVariable FeedbackType type) {

        logger.info("Searching feedback by type: {}", type);

        List<FeedbackResponse> responseList = new ArrayList<>();

        for (Feedback feedback : feedbackService.getFeedbackByType(type)) {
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
    @GetMapping("/customer")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByCustomerName(
            @RequestParam String name) {

        logger.info("Searching feedback by customer name: {}", name);

        List<FeedbackResponse> responseList = new ArrayList<>();

        // convert each Feedback object to FeedbackResponse
        for (Feedback feedback : feedbackService.getFeedbackByCustomerName(name)) {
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
}
