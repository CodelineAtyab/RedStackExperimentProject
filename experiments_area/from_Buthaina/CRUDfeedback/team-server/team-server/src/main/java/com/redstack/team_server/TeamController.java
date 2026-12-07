package com.redstack.team_server;

import java.util.Map;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TeamController {

    private final FeedbackService feedbackService;

    public TeamController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    // CREATE
    @PostMapping("/feedback")
    public Feedback createFeedback(@RequestBody Feedback feedback) {
        return feedbackService.addFeedback(feedback);
    }

    // READ
    @GetMapping("/feedback")
    public List<Feedback> getAllFeedback() {
        return feedbackService.getAllFeedback();
    }

    // UPDATE
    @PutMapping("/feedback/{id}")
    public Feedback updateFeedback(
            @PathVariable int id,
            @RequestBody Feedback feedback) {

        Feedback updated = feedbackService.updateFeedback(
                id, feedback.getMessage());

        if (updated == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Feedback not found");
        }

        return updated;
    }

    // DELETE
    @DeleteMapping("/feedback/{id}")
    public Map<String, Object> deleteFeedback(@PathVariable int id) {

        boolean deleted = feedbackService.deleteFeedback(id);

        if (!deleted) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Feedback not found");
        }

        return Map.of(
                "id", id,
                "deleted", deleted
        );
    }
}