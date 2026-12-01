package com.example.FeedbackLinked.controller;
import com.example.FeedbackLinked.model.Feedback;
import com.example.FeedbackLinked.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    // POST
    @PostMapping
    public ResponseEntity<?> addFeedback(@RequestBody Feedback feedback) {

        Feedback newFeedback = feedbackService.addFeedback(feedback);

        if (newFeedback == null) {
            return new ResponseEntity<>("Customer not found",
                    HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(newFeedback, HttpStatus.CREATED);
    }

    // GET all feedback
    @GetMapping
    public List<Feedback> getAllFeedback() {
        return feedbackService.getAllFeedback();
    }

    // GET feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedback(@PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {
            return new ResponseEntity<>("Feedback not found",
                    HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(feedback, HttpStatus.OK);
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody Feedback updatedFeedback) {

        Feedback feedback = feedbackService.updateFeedback(id, updatedFeedback);

        if (feedback == null) {

            if (feedbackService.getFeedbackById(id) == null) {
                return new ResponseEntity<>("Feedback not found",
                        HttpStatus.NOT_FOUND);
            }

            return new ResponseEntity<>("Customer not found",
                    HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(feedback, HttpStatus.OK);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {

        if (!feedbackService.deleteFeedback(id)) {
            return new ResponseEntity<>("Feedback not found",
                    HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>("Removed", HttpStatus.OK);
    }
}
