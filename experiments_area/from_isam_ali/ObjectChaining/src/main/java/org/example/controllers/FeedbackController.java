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

    // 201 Created, or 400 Bad Request when the customerId does not exist
    @PostMapping
    public ResponseEntity<FeedbackResponse> create(@RequestBody FeedbackRequest request) {
        if (!feedbackService.customerExists(request.getCustomerId())) {
            FeedbackResponse refused = new FeedbackResponse(null, request.getMessage(), request.getCustomerId())
                    .setStatus("Refused: no customer with id " + request.getCustomerId() + " exists");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(refused);
        }

        // request DTO -> model, by hand
        Feedback feedback = new Feedback("f" + nextId++, request.getMessage(), request.getCustomerId());
        Feedback created = feedbackService.create(feedback);

        // model -> response DTO, by hand
        FeedbackResponse response = new FeedbackResponse(created.getId(), created.getMessage(), created.getCustomerId())
                .setStatus("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // not changed in this ticket
    @GetMapping
    public ResponseEntity<List<Feedback>> getAll() {
        return ResponseEntity.ok(feedbackService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getOne(@PathVariable String id) {
        Optional<Feedback> found = feedbackService.getOne(id);
        if (found.isPresent()) {
            Feedback feedback = found.get();
            FeedbackResponse response = new FeedbackResponse(feedback.getId(), feedback.getMessage(), feedback.getCustomerId())
                    .setStatus("Feedback exists");
            return ResponseEntity.ok(response);
        }
        FeedbackResponse notFound = new FeedbackResponse(null, null, null)
                .setStatus("Feedback " + id + " not found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
    }

    // not changed in this ticket
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Feedback updated) {
        if (!feedbackService.customerExists(updated.getCustomerId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Refused: no customer with id " + updated.getCustomerId() + " exists");
        }
        Optional<Feedback> result = feedbackService.update(id, updated);
        if (result.isPresent()) {
            return ResponseEntity.ok(result.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback " + id + " not found");
    }

    // not changed in this ticket
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOne(@PathVariable String id) {
        if (feedbackService.deleteOne(id)) {
            return ResponseEntity.ok("Feedback " + id + " deleted");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback " + id + " not found");
    }
}
