
package com.example.DTO.Controller;

import com.example.DTO.Customer;
import com.example.DTO.FeedbackType;
import com.example.DTO.Feedback;
import com.example.DTO.FeedbackRequest;
import com.example.DTO.FeedbackResponse;
import com.example.DTO.Service.CustomerService;
import com.example.DTO.Service.FeedbackService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<FeedbackResponse> createFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {
            FeedbackResponse error = new FeedbackResponse()
                    .setStatusMessage("X-Customer-Id header is required");

            return ResponseEntity.badRequest().body(error);
        }

        if (customerService.getCustomerById(customerId).isEmpty()) {
            FeedbackResponse error = new FeedbackResponse()
                    .setStatusMessage("customer " + customerId + " does not exist");

            return ResponseEntity.badRequest().body(error);
        }

        if (request.comment == null || request.comment.isBlank()) {
            FeedbackResponse error = new FeedbackResponse()
                    .setStatusMessage("comment is required");

            return ResponseEntity.badRequest().body(error);
        }

        if (request.type == null) {
            FeedbackResponse error = new FeedbackResponse()
                    .setStatusMessage("type is required");

            return ResponseEntity.badRequest().body(error);
        }

        Feedback feedback = new Feedback();
        feedback.comment = request.comment;
        feedback.type = request.type;
        feedback.byCustomer = customerService.getCustomerById(customerId).get();
        feedbackService.saveFeedback(feedback);

        FeedbackResponse response = new FeedbackResponse()
                .setFeedbackId(feedback.id)
                .setMessage(feedback.comment)
                .setStatusMessage("Created")
                .setType(feedback.type)
                .setBelongsToId(feedback.byCustomer.id);

        return ResponseEntity.status(201).body(response);
    }

    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedbacks() {

        List<Feedback> list = feedbackService.getAllFeedbacks();

        log.info("GET /feedbacks - returned {} feedbacks", list.size());

        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(@PathVariable String id) {

        return feedbackService.getFeedbackById(id)
                .map(feedback -> {
                    FeedbackResponse response = new FeedbackResponse()
                            .setFeedbackId(feedback.id)
                            .setMessage(feedback.comment)
                            .setStatusMessage("Feedback found")
                            .setType(feedback.type)
                            .setBelongsToId(feedback.byCustomer.id);

                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    FeedbackResponse notFound = new FeedbackResponse()
                            .setStatusMessage("ID not found");

                    return ResponseEntity.status(404).body(notFound);
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable String id) {

        if (feedbackService.getFeedbackById(id).isPresent()) {
            feedbackService.deleteFeedback(id);
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }





    @GetMapping("/type/{type}")
    public ResponseEntity<List<Feedback>> getFeedbacksByType(
            @PathVariable FeedbackType type) {

        return ResponseEntity.ok(
                feedbackService.getFeedbacksByType(type)
        );
    }




    @GetMapping("/customer")
    public ResponseEntity<List<Feedback>> getFeedbacksByCustomerName(
            @RequestParam String name) {

        return ResponseEntity.ok(
                feedbackService.getFeedbacksByCustomerName(name)
        );
    }


    private static final Logger log =
            LoggerFactory.getLogger(FeedbackController.class);

}
