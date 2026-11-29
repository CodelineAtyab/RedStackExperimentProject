package org.example;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private final Datastore store;

    public FeedbackController(Datastore store) {
        this.store = store;
    }

    @GetMapping
    public List<FeedbackResponse> getAllFeedback() {
        return store.getFeedbackList().stream()
                .map(f -> new FeedbackResponse(f.id(), f.message(), f.customerId())
                        .setStatusMessage("Feedback exists"))
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(@PathVariable String id) {
        Feedback feedback = store.getFeedbackList().stream()
                .filter(f -> f.id().equals(id))
                .findFirst()
                .orElse(null);

        if (feedback == null) {
            FeedbackResponse notFound = new FeedbackResponse(id, null, null)
                    .setStatusMessage("Feedback with ID " + id + " not found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }

        FeedbackResponse response = new FeedbackResponse(feedback.id(), feedback.message(), feedback.customerId())
                .setStatusMessage("Feedback exists");
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> createFeedback(@RequestBody FeedbackRequest request) {
        boolean customerExists = store.getCustomers().stream()
                .anyMatch(c -> c.id().equals(request.customerId));

        if (!customerExists) {
            FeedbackResponse missingCustomer = new FeedbackResponse(request.id, request.message, request.customerId)
                    .setStatusMessage("Customer ID '" + request.customerId + "' does not exist.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(missingCustomer);
        }

        Feedback feedback = new Feedback(request.id, request.message, request.customerId);
        store.getFeedbackList().add(feedback);

        FeedbackResponse response = new FeedbackResponse(feedback.id(), feedback.message(), feedback.customerId())
                .setStatusMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(@PathVariable String id, @RequestBody FeedbackRequest incoming) {
        boolean customerExists = store.getCustomers().stream()
                .anyMatch(c -> c.id().equals(incoming.customerId));

        if (!customerExists) {
            FeedbackResponse missingCustomer = new FeedbackResponse(id, incoming.message, incoming.customerId)
                    .setStatusMessage("Associated Customer ID '" + incoming.customerId + "' does not exist.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(missingCustomer);
        }

        List<Feedback> list = store.getFeedbackList();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id().equals(id)) {
                Feedback updated = new Feedback(id, incoming.message, incoming.customerId);
                list.set(i, updated);

                FeedbackResponse response = new FeedbackResponse(updated.id(), updated.message(), updated.customerId())
                        .setStatusMessage("Updated");
                return ResponseEntity.ok(response);
            }
        }

        FeedbackResponse notFound = new FeedbackResponse(id, null, null)
                .setStatusMessage("Feedback with ID " + id + " not found.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {
        boolean removed = store.getFeedbackList().removeIf(f -> f.id().equals(id));
        if (!removed) {
            return ResponseEntity.status(404).body("Feedback with ID " + id + " not found.");
        }
        return ResponseEntity.ok("Successfully deleted feedback with ID: " + id);
    }
}