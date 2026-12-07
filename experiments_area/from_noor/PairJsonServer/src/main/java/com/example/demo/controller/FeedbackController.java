package com.example.demo.controller;

import com.example.demo.model.Feedback;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(path = "/feedback")
public class FeedbackController {

    private final List<Feedback> feedbackList = new ArrayList<>();
    private int nextId = 1;

    @GetMapping
    public List<Feedback> getAllFeedback() {
        return feedbackList;
    }

    @PostMapping
    public Feedback addFeedback(@RequestBody Feedback feedback) {
        feedback.setId(nextId);
        nextId++;
        feedbackList.add(feedback);
        return feedback;
    }

    @PutMapping("/{id}")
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

    @DeleteMapping("/{id}")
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