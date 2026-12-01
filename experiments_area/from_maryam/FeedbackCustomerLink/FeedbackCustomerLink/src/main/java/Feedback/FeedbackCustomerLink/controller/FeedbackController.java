
package Feedback.FeedbackCustomerLink.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import Feedback.FeedbackCustomerLink.model.Feedback;
import Feedback.FeedbackCustomerLink.service.FeedbackService;

import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<?> addFeedback(@RequestBody Feedback feedback) {

        Feedback newFeedback = feedbackService.addFeedback(feedback);

        if (newFeedback == null) {
            return ResponseEntity.status(404).body("Customer not found");
        }

        return ResponseEntity.ok(newFeedback);
    }

    @GetMapping
    public List<Feedback> getAllFeedback() {
        return feedbackService.getAllFeedback();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedback(@PathVariable String id) {

        Feedback foundFeedback = feedbackService.getFeedback(id);

        if (foundFeedback != null) {
            return ResponseEntity.ok(foundFeedback);
        }

        return ResponseEntity.status(404).body("Feedback not found");
    }
}
