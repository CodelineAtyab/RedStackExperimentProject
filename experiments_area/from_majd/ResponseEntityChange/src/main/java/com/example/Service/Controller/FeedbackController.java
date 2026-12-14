
package com.example.Service.Controller;

import com.example.Service.Feedback;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.UUID;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    public ArrayList<Feedback> feedbackList = new ArrayList<>();

    @PostMapping
    public ResponseEntity<?> createFeedback(@RequestBody Feedback feedback) {

        if (feedback.message == null || feedback.message.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Feedback message is required");
        }

        feedback.id = UUID.randomUUID().toString();

        feedbackList.add(feedback);

        return ResponseEntity.status(HttpStatus.CREATED).body(feedback);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedbackById(@PathVariable String id) {

        for (Feedback feedback : feedbackList) {
            if (feedback.id != null && feedback.id.equals(id)) {
                return ResponseEntity.ok(feedback);
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback with id "+id+" not found");

    }

    @GetMapping
    public ResponseEntity<ArrayList<Feedback>> getAllFeedbacks() {
        return ResponseEntity.ok(feedbackList);
    }
}
