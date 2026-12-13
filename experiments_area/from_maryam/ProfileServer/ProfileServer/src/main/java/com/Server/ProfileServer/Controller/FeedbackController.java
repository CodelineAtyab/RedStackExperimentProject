
package com.Server.ProfileServer.Controller;

import com.Server.ProfileServer.model.Feedback;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private final List<Feedback> feedbackList = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    // Create feedback
    @PostMapping
    public ResponseEntity<Feedback> addFeedback(
            @RequestBody Feedback feedback) {

        feedback.setId(idCounter.getAndIncrement());
        feedbackList.add(feedback);

        return ResponseEntity.status(HttpStatus.CREATED).body(feedback);
    }

    // Get all feedback
    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedback() {

        return ResponseEntity.ok(feedbackList);
    }

    // Update feedback
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable int id,
            @RequestBody Map<String, String> request) {

        for (Feedback feedback : feedbackList) {

            if (feedback.getId() != null && feedback.getId().equals(id)) {

                feedback.setMessage(request.get("message"));

                return ResponseEntity.ok(feedback);
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Feedback not found"));
    }

    // Delete feedback
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable int id) {

        for (int i = 0; i < feedbackList.size(); i++) {

            if (feedbackList.get(i).getId() != null
                    && feedbackList.get(i).getId().equals(id)) {

                feedbackList.remove(i);

                return ResponseEntity.ok(
                        Map.of("message", "Feedback deleted", "id", id)
                );
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Feedback not found"));
    }
}
