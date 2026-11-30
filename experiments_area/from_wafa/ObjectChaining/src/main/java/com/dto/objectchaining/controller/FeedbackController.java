package com.dto.objectchaining.controller;

import com.dto.objectchaining.dto.FeedbackRequest;
import com.dto.objectchaining.dto.FeedbackResponse;
import com.dto.objectchaining.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        return feedbackService.getAllFeedback();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(
            @PathVariable String id) {

        return feedbackService.getFeedback(id);
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestBody FeedbackRequest request) {

        return feedbackService.addFeedback(request);
    }
}