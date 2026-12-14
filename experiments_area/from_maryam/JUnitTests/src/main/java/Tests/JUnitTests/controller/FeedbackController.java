package Tests.JUnitTests.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import Tests.JUnitTests.model.Feedback;
import Tests.JUnitTests.service.FeedbackService;
import Tests.JUnitTests.dto.FeedbackRequest;
import Tests.JUnitTests.dto.FeedbackResponse;

import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<?> addFeedback(
            @RequestBody FeedbackRequest request) {

        if (request == null || request.getMessage() == null
                || request.getMessage().isBlank()) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Feedback message is required");
        }

        if (request.getCustomerId()== null || request.getCustomerId().isBlank()){

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Customer ID is required");
        }

        Feedback feedback = new Feedback(
                null,
                request.getMessage(),
                request.getCustomerId()
        );

        Feedback newFeedback = feedbackService.addFeedback(feedback);

        if (newFeedback == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Customer " + request.getCustomerId() + " does not exist");
        }

        FeedbackResponse response = new FeedbackResponse(
                newFeedback.getId(),
                newFeedback.getMessage(),
                newFeedback.getCustomerId()
        ).setFeedbackId(newFeedback.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {

        List<FeedbackResponse> responseList = new ArrayList<>();

        for (Feedback feedback : feedbackService.getAllFeedback()) {

            FeedbackResponse response = new FeedbackResponse(
                    feedback.getId(),
                    feedback.getMessage(),
                    feedback.getCustomerId()
            );

            responseList.add(response);
        }

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedback(@PathVariable String id) {

        Feedback foundFeedback = feedbackService.getFeedback(id);

        if (foundFeedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback " + id + " not found");
        }

        FeedbackResponse response = new FeedbackResponse(
                foundFeedback.getId(),
                foundFeedback.getMessage(),
                foundFeedback.getCustomerId()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
