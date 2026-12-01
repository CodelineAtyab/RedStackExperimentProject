package org.example;

import org.example.dto.FeedbackRequest;
import org.example.dto.FeedbackResponse;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.example.service.FeedbackService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private final FeedbackService service;

    public FeedbackController(FeedbackService service) {
        this.service = service;
    }

    // POST create feedback
    @PostMapping
    public ResponseEntity<FeedbackResponse> create(
            @RequestBody FeedbackRequest request) {
        try {
            Feedback item = service.create(request.customerId, request.message);
            return ResponseEntity.status(201).body(new FeedbackResponse(item.id, item.customerId, item.message).setStatusMessage("Feedback created"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new FeedbackResponse(null, request.customerId, null).setStatusMessage("Customer does not exist"));
        }
    }

    // GET all feedback
    @GetMapping
    public List<Feedback> getAll() {
        return service.getAll();
    }

    // GET feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getOne(
            @PathVariable String id) {
        try {
            Feedback item = service.getOne(id);
            return ResponseEntity.ok(new FeedbackResponse(item.id, item.customerId, item.message).setStatusMessage("Feedback exists"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(404).body(new FeedbackResponse(id, null, null).setStatusMessage("Feedback not found"));
        }
    }

    // PUT update feedback
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable String id,
            @RequestBody Feedback replacement) {
        try {
            return ResponseEntity.ok(service.update(id, replacement));
        } catch (NoSuchElementException e) {
            return notFound(id);
        } catch (IllegalArgumentException e) {
            return unknownCustomer(replacement.customerId);
        }
    }

    // DELETE feedback
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        try {
            service.delete(id);
            return ResponseEntity.ok(Map.of("message", "Feedback " + id + " removed"));
        } catch (NoSuchElementException e) {
            return notFound(id);
        }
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
