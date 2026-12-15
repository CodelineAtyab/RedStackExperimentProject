package com.reddesk.desk_api.controller;

import com.reddesk.desk_api.dto.FeedbackRequest;
import com.reddesk.desk_api.dto.FeedbackResponse;
import com.reddesk.desk_api.model.Feedback;
import com.reddesk.desk_api.service.CustomerService;
import com.reddesk.desk_api.service.FeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/feedbacks")
public class FeedbackController {
    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    @Autowired
    FeedbackService feedbackService;

    @Autowired
    CustomerService customerService;

    @GetMapping
    public List<FeedbackResponse> getFeedbacks(){
        log.info("GET /feedbacks - fetching all feedbacks");
        List<Feedback> unMaskedFeedbacks = feedbackService.getAllFeedbacks();
        List<FeedbackResponse> maskedFeedbacks = unMaskedFeedbacks.stream().map((currOriginalFeedback) -> {
            return new FeedbackResponse(currOriginalFeedback.comment, currOriginalFeedback.type, currOriginalFeedback.byCustomer.id);
        }).toList();

        log.info("GET /feedbacks - returned {} feedbacks", maskedFeedbacks.size());
        return maskedFeedbacks;
    }

    @GetMapping(path = "/comments")
    public List<String> getAllCommentsOnly() {
        log.info("GET /feedbacks/comments - fetching all comments");
        return feedbackService.getAllCommentsOnAllFeedbacks();
    }

    @PostMapping
    public ResponseEntity<FeedbackRequest> createFeedback(@RequestBody FeedbackRequest feedbackRequest) {
        log.info("POST /feedbacks - creating {} feedback for customer {}", feedbackRequest.type, feedbackRequest.belongsToId);
        Feedback addedFeedback = feedbackService.createFeedback(feedbackRequest.comment, feedbackRequest.type, customerService.getSpecificCustomer(feedbackRequest.belongsToId));
        return ResponseEntity.status(HttpStatus.CREATED).body(new FeedbackRequest(addedFeedback.comment, addedFeedback.type, addedFeedback.byCustomer.id));
    }

}
