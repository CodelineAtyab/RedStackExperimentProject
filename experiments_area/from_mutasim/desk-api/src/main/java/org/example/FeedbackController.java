package org.example;

import org.example.dto.FeedbackRequest;
import org.example.dto.FeedbackResponse;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private final InMemoryStore store;

    public FeedbackController(InMemoryStore store) {
        this.store = store;
    }

    // POST create feedback
    @PostMapping
    public ResponseEntity<FeedbackResponse> create(
            @RequestBody FeedbackRequest request) {

        if (!customerExists(request.customerId)) {

            FeedbackResponse response =
                    new FeedbackResponse(null, request.customerId, null)
                            .setStatusMessage("Customer does not exist");

            return ResponseEntity.badRequest().body(response);
        }

        String id = UUID.randomUUID().toString();

        Feedback feedback = new Feedback(
                id,
                request.message,
                request.customerId
        );

        store.feedback.add(feedback);

        FeedbackResponse response =
                new FeedbackResponse(
                        feedback.id,
                        feedback.customerId,
                        feedback.message
                ).setStatusMessage("Feedback created");

        return ResponseEntity.status(201).body(response);
    }

    // GET all feedback
    @GetMapping
    public List<Feedback> getAll() {
        return store.feedback;
    }

    // GET feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getOne(
            @PathVariable String id) {

        for (Feedback feedback : store.feedback) {

            if (id.equals(feedback.id)) {

                FeedbackResponse response =
                        new FeedbackResponse(
                                feedback.id,
                                feedback.customerId,
                                feedback.message
                        ).setStatusMessage("Feedback exists");

                return ResponseEntity.ok(response);
            }
        }

        FeedbackResponse response =
                new FeedbackResponse(id, null, null)
                        .setStatusMessage("Feedback not found");

        return ResponseEntity.status(404).body(response);
    }

    // PUT update feedback
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable String id,
            @RequestBody Feedback replacement) {

        for (int i = 0; i < store.feedback.size(); i++) {

            if (id.equals(store.feedback.get(i).id)) {

                if (!customerExists(replacement.customerId)) {
                    return unknownCustomer(replacement.customerId);
                }

                replacement.id = id;
                store.feedback.set(i, replacement);

                return ResponseEntity.ok(replacement);
            }
        }

        return notFound(id);
    }

    // DELETE feedback
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {

        boolean removed =
                store.feedback.removeIf(f -> id.equals(f.id));

        if (!removed) {
            return notFound(id);
        }

        return ResponseEntity.ok(
                Map.of("message", "Feedback " + id + " removed")
        );
    }

    private boolean customerExists(String id) {

        return store.customers.stream()
                .anyMatch(c -> id != null && id.equals(c.id));
    }

    private ResponseEntity<Map<String, String>> unknownCustomer(
            String id) {

        return ResponseEntity.badRequest().body(
                Map.of("message",
                        "Customer with id " + id + " does not exist")
        );
    }

    private ResponseEntity<Map<String, String>> notFound(String id) {

        return ResponseEntity.status(404).body(
                Map.of("message",
                        "Feedback with id " + id + " not found")
        );
    }
}