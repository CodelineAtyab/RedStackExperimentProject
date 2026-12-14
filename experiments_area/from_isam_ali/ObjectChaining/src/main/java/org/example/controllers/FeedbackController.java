package org.example.controllers;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.example.Feedback;
import org.example.enums.FeedbackType;
import org.example.request.FeedbackRequest;
import org.example.request.FeedbackUpdateRequest;
import org.example.response.FeedbackResponse;
import org.example.services.FeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    @Autowired
    private FeedbackService feedbackService;

    private int nextId = 1;   // the server creates ids, the client cannot send one

    // The customer id comes from the X-Customer-Id header, message and type from the body.
    // A type that is not in the FeedbackType enum never reaches this method:
    // handleUnreadableBody (at the bottom) answers it with a 400 and a clear message.
    // 201, or 400 when the header, message or type is missing/blank, or the customer does not exist
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<FeedbackResponse> create(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody FeedbackRequest request) {

        if (isBlank(customerId)) {
            return badRequest(request.getMessage(), request.getType(), customerId, "X-Customer-Id header is required");
        }
        if (isBlank(request.getMessage())) {
            return badRequest(request.getMessage(), request.getType(), customerId, "message is required");
        }
        if (request.getType() == null) {
            return badRequest(request.getMessage(), request.getType(), customerId, "type is required");
        }
        if (!feedbackService.customerExists(customerId)) {
            return badRequest(request.getMessage(), request.getType(), customerId,
                    "customer " + customerId + " does not exist");
        }

        // request DTO + header -> model, by hand
        Feedback feedback = new Feedback("f" + nextId++, request.getMessage(), request.getType());
        Feedback created = feedbackService.create(feedback, customerId);

        // model -> response DTO, by hand
        FeedbackResponse response = toResponse(created).setStatus("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 200, also when the list is empty
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<Feedback>> getAll() {
        return ResponseEntity.ok(feedbackService.getAll());
    }

    // 200, also when the list is empty
    @GetMapping("/type/{type}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<Feedback>> getByType(@PathVariable FeedbackType type) {
        List<Feedback> result = feedbackService.getByType(type);
        log.info("GET /feedback/type/{} - returned {} feedbacks", type, result.size());
        if (result.isEmpty()) {
            log.warn("GET /feedback/type/{} - no feedback found", type);
        }
        return ResponseEntity.ok(result);
    }

    // 200, also when the list is empty
    @GetMapping("/customer")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<Feedback>> getByCustomerName(@RequestParam String name) {
        List<Feedback> result = feedbackService.getByCustomerName(name);
        log.info("GET /feedback/customer?name={} - returned {} feedbacks", name, result.size());
        if (result.isEmpty()) {
            log.warn("GET /feedback/customer?name={} - no feedback found for that name", name);
        }
        return ResponseEntity.ok(result);
    }

    // 200, or 404 when the id in the path does not exist
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<FeedbackResponse> getOne(@PathVariable String id) {
        Optional<Feedback> found = feedbackService.getOne(id);
        if (found.isPresent()) {
            return ResponseEntity.ok(toResponse(found.get()).setStatus("Feedback exists"));
        }
        return notFound(id);
    }

    // 200, or 400 for a bad body (checked first), or 404 when the id in the path does not exist
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeedbackResponse> update(@PathVariable String id, @RequestBody FeedbackUpdateRequest request) {
        if (isBlank(request.getMessage())) {
            return badRequest(request.getMessage(), request.getType(), request.getCustomerId(), "message is required");
        }
        if (request.getType() == null) {
            return badRequest(request.getMessage(), request.getType(), request.getCustomerId(), "type is required");
        }
        if (isBlank(request.getCustomerId())) {
            return badRequest(request.getMessage(), request.getType(), request.getCustomerId(), "customerId is required");
        }
        if (!feedbackService.customerExists(request.getCustomerId())) {
            return badRequest(request.getMessage(), request.getType(), request.getCustomerId(),
                    "customer " + request.getCustomerId() + " does not exist");
        }

        Feedback changes = new Feedback(null, request.getMessage(), request.getType());
        Optional<Feedback> result = feedbackService.update(id, changes, request.getCustomerId());
        if (result.isPresent()) {
            return ResponseEntity.ok(toResponse(result.get()).setStatus("Updated"));
        }
        return notFound(id);
    }

    // 202 Accepted, or 404 when the id in the path does not exist
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteOne(@PathVariable String id) {
        if (feedbackService.deleteOne(id)) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("Feedback " + id + " deleted");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback " + id + " not found");
    }

    private FeedbackResponse toResponse(Feedback feedback) {
        return new FeedbackResponse(feedback.getId(), feedback.getMessage(), feedback.getType(), feedback.getCustomerId());
    }

    private ResponseEntity<FeedbackResponse> badRequest(String message, FeedbackType type, String customerId, String problem) {
        FeedbackResponse bad = new FeedbackResponse(null, message, type, customerId)
                .setStatus(problem);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(bad);
    }

    private ResponseEntity<FeedbackResponse> notFound(String id) {
        FeedbackResponse notFound = new FeedbackResponse(null, null, null, null)
                .setStatus("Feedback " + id + " not found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    // A body like {"message":"x","type":"banana"} cannot be turned into the request DTO,
    // so Spring throws this before the controller method runs. Answer with a clear 400.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleUnreadableBody(HttpMessageNotReadableException ex) {
        if (ex.getCause() instanceof InvalidFormatException invalid
                && FeedbackType.class.equals(invalid.getTargetType())) {
            return ResponseEntity.badRequest()
                    .body("type must be one of " + Arrays.toString(FeedbackType.values()));
        }
        return ResponseEntity.badRequest().body("request body is missing or is not valid JSON");
    }
}