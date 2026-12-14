package com.redstack.ProfileServer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/feedback")
public class ProfileController {
     private final List<Feedback> feedbackItems = new ArrayList<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    @PostMapping
    public ResponseEntity<Feedback> createFeedback(
            @RequestBody FeedbackInput request) {

        int id = nextId.getAndIncrement();
        Feedback created = new Feedback(id, request.name(), request.message());
        feedbackItems.add(created);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<Feedback> getFeedback() {
        return feedbackItems;
    }

    @PutMapping("/{id}")
    public ResponseEntity<Feedback> updateFeedback(@PathVariable int id, @RequestBody FeedbackUpdate request) {

        for (int index = 0; index < feedbackItems.size(); index++) {
            Feedback current = feedbackItems.get(index);

            if (current.id() == id) {
                Feedback updated = new Feedback(current.id(),current.name(),request.message());

                feedbackItems.set(index, updated);
                return ResponseEntity.ok(updated);
            }
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable int id) {
        boolean removed = feedbackItems.removeIf(item -> item.id() == id);

        if (!removed) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    public record Feedback(int id, String name, String message) {
    }

    public record FeedbackInput(String name, String message) {
    }

    public record FeedbackUpdate(String message) {
    }
}
