package org.example.controllers;

import java.util.List;
import java.util.Optional;

import org.example.Feedback;
import org.example.request.FeedbackRequest;
import org.example.response.FeedbackResponse;
import org.example.services.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    private int nextId = 1;   // the server creates ids, the client cannot send one

    // 201, or 400 when message or customerId is missing/blank, or the customer does not exist
    @PostMapping
    public ResponseEntity<FeedbackResponse> create(@RequestBody FeedbackRequest request) {
        ResponseEntity<FeedbackResponse> problem = checkBody(request);
        if (problem != null) {
            return problem;
        }

        // request DTO -> model, by hand
        Feedback feedback = new Feedback("f" + nextId++, request.getMessage(), request.getCustomerId());
        Feedback created = feedbackService.create(feedback);

        // model -> response DTO, by hand
        FeedbackResponse response = new FeedbackResponse(created.getId(), created.getMessage(), created.getCustomerId())
                .setStatus("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 200, also when the list is empty
    @GetMapping
    public ResponseEntity<List<Feedback>> getAll() {
        return ResponseEntity.ok(feedbackService.getAll());
    }

    // 200, or 404 when the id in the path does not exist
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getOne(@PathVariable String id) {
        Optional<Feedback> found = feedbackService.getOne(id);
        if (found.isPresent()) {
            Feedback feedback = found.get();
            FeedbackResponse response = new FeedbackResponse(feedback.getId(), feedback.getMessage(), feedback.getCustomerId())
                    .setStatus("Feedback exists");
            return ResponseEntity.ok(response);
        }
        return notFound(id);
    }

    // 200, or 400 for a bad body (checked first), or 404 when the id in the path does not exist
    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponse> update(@PathVariable String id, @RequestBody FeedbackRequest request) {
        ResponseEntity<FeedbackResponse> problem = checkBody(request);
        if (problem != null) {
            return problem;
        }

        Feedback changes = new Feedback(null, request.getMessage(), request.getCustomerId());
        Optional<Feedback> result = feedbackService.update(id, changes);
        if (result.isPresent()) {
            Feedback updated = result.get();
            FeedbackResponse response = new FeedbackResponse(updated.getId(), updated.getMessage(), updated.getCustomerId())
                    .setStatus("Updated");
            return ResponseEntity.ok(response);
        }
        return notFound(id);
    }

    // 202 Accepted, or 404 when the id in the path does not exist
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOne(@PathVariable String id) {
        if (feedbackService.deleteOne(id)) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("Feedback " + id + " deleted");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback " + id + " not found");
    }

    // returns a 400 answer when the body is wrong, or null when the body is fine
    private ResponseEntity<FeedbackResponse> checkBody(FeedbackRequest request) {
        if (isBlank(request.getMessage())) {
            return badRequest(request, "message is required");
        }
        if (isBlank(request.getCustomerId())) {
            return badRequest(request, "customerId is required");
        }
        if (!feedbackService.customerExists(request.getCustomerId())) {
            return badRequest(request, "customer " + request.getCustomerId() + " does not exist");
        }
        return null;
    }

    private ResponseEntity<FeedbackResponse> badRequest(FeedbackRequest request, String message) {
        FeedbackResponse bad = new FeedbackResponse(null, request.getMessage(), request.getCustomerId())
                .setStatus(message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(bad);
    }

    private ResponseEntity<FeedbackResponse> notFound(String id) {
        FeedbackResponse notFound = new FeedbackResponse(null, null, null)
                .setStatus("Feedback " + id + " not found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}