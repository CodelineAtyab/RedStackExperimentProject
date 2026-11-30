package org.example.controllers;

import java.util.List;
import java.util.Optional;

import org.example.Feedback;
import org.example.request.FeedbackRequest;
import org.example.request.FeedbackUpdateRequest;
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

    // The customer id comes from the X-Customer-Id header, the message from the body.
    // required = false: Spring does not answer a missing header itself, my own checks do (400 + message).
    // 201, or 400 when the header is missing/blank, the message is missing/blank, or the customer does not exist
    @PostMapping
    public ResponseEntity<FeedbackResponse> create(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody FeedbackRequest request) {

        if (isBlank(customerId)) {
            return badRequest(request.getMessage(), customerId, "X-Customer-Id header is required");
        }
        if (isBlank(request.getMessage())) {
            return badRequest(request.getMessage(), customerId, "message is required");
        }
        if (!feedbackService.customerExists(customerId)) {
            return badRequest(request.getMessage(), customerId, "customer " + customerId + " does not exist");
        }

        // request DTO + header -> model, by hand
        Feedback feedback = new Feedback("f" + nextId++, request.getMessage(), customerId);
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

    // Not changed in #710: the customerId still comes from the body here.
    // 200, or 400 for a bad body (checked first), or 404 when the id in the path does not exist
    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponse> update(@PathVariable String id, @RequestBody FeedbackUpdateRequest request) {
        if (isBlank(request.getMessage())) {
            return badRequest(request.getMessage(), request.getCustomerId(), "message is required");
        }
        if (isBlank(request.getCustomerId())) {
            return badRequest(request.getMessage(), request.getCustomerId(), "customerId is required");
        }
        if (!feedbackService.customerExists(request.getCustomerId())) {
            return badRequest(request.getMessage(), request.getCustomerId(),
                    "customer " + request.getCustomerId() + " does not exist");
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

    private ResponseEntity<FeedbackResponse> badRequest(String message, String customerId, String problem) {
        FeedbackResponse bad = new FeedbackResponse(null, message, customerId)
                .setStatus(problem);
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