package com.Employees.EmpAPI.Controller;

import com.Employees.EmpAPI.DTO.FeedbackRequest;
import com.Employees.EmpAPI.DTO.FeedbackResponse;
import com.Employees.EmpAPI.Models.Feedback;
import com.Employees.EmpAPI.Service.FeedbackService;
import com.Employees.EmpAPI.enums.FeedbackType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {
    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    private final FeedbackService feedback;

    public FeedbackController(FeedbackService feedback) {
        this.feedback = feedback;
    }

    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getFeedback() {
        return ResponseEntity.ok(feedback.findAll().stream().map(this::toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSpecific(@PathVariable String id) {
        Feedback entry = feedback.findById(id);
        if (entry == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Review not found"));
        }
        return ResponseEntity.ok(toResponse(entry));
    }

    @PostMapping
    public ResponseEntity<?> newFeedback(@RequestBody FeedbackRequest request,
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Validation failed", "errors", Map.of("X-Customer-Id", "Header is required and cannot be blank.")));
        }
        Map<String, String> errors = validateFeedback(request);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Validation failed", "errors", errors));
        }
        Feedback entry = feedback.create(request.message, customerId, request.type);
        if (entry == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Customer does not exist."));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(entry));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody FeedbackRequest request) {
        Map<String, String> errors = validateFeedback(request);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Validation failed", "errors", errors));
        }
        Feedback entry = feedback.update(id, request.message, request.type);
        if (entry == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Cannot update. Feedback with ID " + id + " not found."));
        }
        return ResponseEntity.ok(toResponse(entry));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        if (!feedback.delete(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Cannot delete. Feedback with ID " + id + " not found."));
        }
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<?> deleteAll(@RequestParam(required = false) Boolean confirm) {
        if (!Boolean.TRUE.equals(confirm)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Validation failed", "errors", Map.of("confirm", "Add ?confirm=true to delete all feedback.")));
        }
        feedback.deleteAll();
        return ResponseEntity.noContent().build();
    }

    private Map<String, String> validateFeedback(FeedbackRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (request.message == null || request.message.isBlank()) {
            errors.put("message", "Feedback message is required and cannot be blank.");
        }
        if (request.type == null) {
            errors.put("type", "Feedback type is required.");
        }
        return errors;
    }

    private FeedbackResponse toResponse(Feedback entry) {
        return new FeedbackResponse(entry.getId(), entry.getCustomerId(), entry.getMessage(), entry.getType());
    }
    @GetMapping("/type/{type}")
    public ResponseEntity<List<FeedbackResponse>> getbyType(@PathVariable FeedbackType type) {
        List<Feedback> entry = feedback.FindByType(type);
        if (entry.isEmpty()) {
            log.warn("Feedback type search for {} returned {} results", type, entry.size());
        } else {
            log.info("Feedback type search for {} returned {} results", type, entry.size());
        }
        return ResponseEntity.ok(entry.stream().map(this::toResponse).toList());
    }
    @GetMapping("/customer/{name}")
    public ResponseEntity<List<FeedbackResponse>> getbyCname(@PathVariable String name) {
        List<Feedback> entry = feedback.feedbackbycustomernamee(name);
        if (entry.isEmpty()) {
            log.warn("Feedback by customer name returned {} results", entry.size());
        } else {
            log.info("Feedback by customer name returned {} results", entry.size());
        }
        return ResponseEntity.ok(entry.stream().map(this::toResponse).toList());
    }

}
