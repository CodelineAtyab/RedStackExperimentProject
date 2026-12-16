package com.server.desk.api.Controllers;

import com.server.desk.api.model.Feedback;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.ArrayList;
import java.util.List;

@RestController
public class FeedbackController {

    private List<Feedback> feedbackList = new ArrayList<>();

    private int nextId = 1;

    @GetMapping("/feedback")
    public List<Feedback> getAllFeedback() {
        return feedbackList;
    }

    @PostMapping("/feedback")
    public Feedback addFeedback(@RequestBody Feedback feedback) {

        Feedback newFeedback = new Feedback(
                nextId++,
                feedback.getName(),
                feedback.getMessage()
        );

        feedbackList.add(newFeedback);

        return newFeedback;
    }

    @PutMapping("/feedback/{id}")
    public ResponseEntity<Feedback> updateFeedback(
            @PathVariable int id,
            @RequestBody Feedback feedback) {

        for (Feedback item : feedbackList) {
            if (item.getId() == id) {
                item.setMessage(feedback.getMessage());

                return ResponseEntity.ok(item);
            }
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/feedback/{id}")
    public ResponseEntity<Feedback> deleteFeedback(@PathVariable int id) {

        for (Feedback item : feedbackList) {
            if (item.getId() == id) {
                feedbackList.remove(item);

                return ResponseEntity.ok(item);
            }
        }

        return ResponseEntity.notFound().build();
    }
}