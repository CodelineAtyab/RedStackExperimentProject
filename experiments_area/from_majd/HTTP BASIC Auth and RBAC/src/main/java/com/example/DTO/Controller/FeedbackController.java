package com.example.DTO.Controller;

import com.example.DTO.Customer;
import com.example.DTO.Feedback;
import com.example.DTO.FeedbackRequest;
import com.example.DTO.FeedbackResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.UUID;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    public ArrayList<Feedback> feedbackList = new ArrayList<>();



    @Autowired
private CustomerController customerController;
    @PostMapping()
    public ResponseEntity<FeedbackResponse> createFeedback( @RequestHeader(value = "X-Customer-Id", required = false) String customerId,@RequestBody FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {
            FeedbackResponse error = new FeedbackResponse()
                    .setStatusMessage("X-Customer-Id header is required");

            return ResponseEntity.badRequest().body(error);
        }




        boolean customerExists = false;

        for (Customer customer : customerController.alCustomer) {
            if (customer.id != null && customer.id.equals(customerId)) {
                customerExists = true;
                break;
            }
        }

        if (!customerExists) {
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
        feedback.id = UUID.randomUUID().toString();
        feedback.comment = request.comment;
        feedback.type = request.type;
        feedback.belongsToId = customerId;
        feedbackList.add(feedback);

        FeedbackResponse response = new FeedbackResponse()
                .setFeedbackId(feedback.id)
                .setMessage(feedback.comment)
                .setStatusMessage("Created").setType(feedback.type)
                .setBelongsToId(feedback.belongsToId);

        return ResponseEntity.status(201).body(response);
    }


    @GetMapping
    public ResponseEntity<ArrayList<Feedback>> getAllFeedbacks() {
        return ResponseEntity.ok(feedbackList);
    }


    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(@PathVariable String id) {
        for (Feedback feedback : feedbackList) {
            if (feedback.id != null && feedback.id.equals(id)) {
                FeedbackResponse response = new FeedbackResponse()
                        .setFeedbackId(feedback.id)
                        .setMessage(feedback.comment)
                        .setStatusMessage("Feedback found");

                return ResponseEntity.ok(response);
            }
        }

        FeedbackResponse notFound = new FeedbackResponse()
                .setStatusMessage("ID not found");

        return ResponseEntity.status(404).body(notFound);
    }



    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable String id) {

        for (Feedback feedback : feedbackList) {
            if (feedback.id != null && feedback.id.equals(id)) {
                feedbackList.remove(feedback);
                return ResponseEntity.noContent().build();
            }
        }

        return ResponseEntity.notFound().build();
    }
}