package com.reddesk.desk_api.controller;

import com.reddesk.desk_api.dto.FeedbackRequest;
import com.reddesk.desk_api.dto.FeedbackResponse;
import com.reddesk.desk_api.model.Feedback;
import com.reddesk.desk_api.service.CustomerService;
import com.reddesk.desk_api.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/feedbacks")
public class FeedbackController {
    @Autowired
    FeedbackService feedbackService;

    @Autowired
    CustomerService customerService;

    @GetMapping
    public List<FeedbackResponse> getFeedbacks(){
        List<Feedback> unMaskedFeedbacks = feedbackService.getAllFeedbacks();
        List<FeedbackResponse> maskedFeedbacks = unMaskedFeedbacks.stream().map((currOriginalFeedback) -> {
            return new FeedbackResponse(currOriginalFeedback.comment, currOriginalFeedback.type, currOriginalFeedback.byCustomer.id);
        }).toList();

        return maskedFeedbacks;
    }

    @PostMapping
    public ResponseEntity<FeedbackRequest> createFeedback(@RequestBody FeedbackRequest feedbackRequest) {
        Feedback addedFeedback = feedbackService.createFeedback(feedbackRequest.comment, feedbackRequest.type, customerService.getSpecificCustomer(feedbackRequest.belongsToId));
        return ResponseEntity.status(HttpStatus.CREATED).body(new FeedbackRequest(addedFeedback.comment, addedFeedback.type, addedFeedback.byCustomer.id));
    }

}
