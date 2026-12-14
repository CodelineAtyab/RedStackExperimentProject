package com.dto.objectchaining.service;

import com.dto.objectchaining.dto.CustomerRequest;
import com.dto.objectchaining.dto.CustomerResponse;
import com.dto.objectchaining.dto.FeedbackRequest;
import com.dto.objectchaining.dto.FeedbackResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FeedbackServiceTest {

    private FeedbackService feedbackService;
    private String customerId;

    @BeforeEach
    public void setUp() {

        CustomerService customerService = new CustomerService();
        feedbackService = new FeedbackService(customerService);

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        ResponseEntity<CustomerResponse> response =
                customerService.addCustomer(request);

        CustomerResponse body = response.getBody();

        assertNotNull(body);

        customerId = body.customerId;
    }



    @Test
    public void addFeedback_validFeedback_returns201() {

        FeedbackRequest request = new FeedbackRequest();
        request.customerId = customerId;
        request.message = "Excellent service";

        ResponseEntity<FeedbackResponse> response =
                feedbackService.addFeedback(request);

        assertEquals(201, response.getStatusCode().value());
    }

    @Test
    public void addFeedback_validFeedback_returnsBody() {

        FeedbackRequest request = new FeedbackRequest();
        request.customerId = customerId;
        request.message = "Excellent service";

        ResponseEntity<FeedbackResponse> response =
                feedbackService.addFeedback(request);

        assertNotNull(response.getBody());
    }

    @Test
    public void addFeedback_validFeedback_returnsSuccess() {

        FeedbackRequest request = new FeedbackRequest();
        request.customerId = customerId;
        request.message = "Excellent service";

        ResponseEntity<FeedbackResponse> response =
                feedbackService.addFeedback(request);

        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    public void addFeedback_unknownCustomer_returns404() {

        FeedbackRequest request = new FeedbackRequest();
        request.customerId = "99";
        request.message = "Excellent service";

        ResponseEntity<FeedbackResponse> response =
                feedbackService.addFeedback(request);

        assertEquals(404, response.getStatusCode().value());
    }


    @Test
    public void getAllFeedback_emptyList_returnsEmptyList() {

        ResponseEntity<List<FeedbackResponse>> response =
                feedbackService.getAllFeedback();

        List<FeedbackResponse> body = response.getBody();

        assertNotNull(body);
        assertTrue(body.isEmpty());
    }

    @Test
    public void getAllFeedback_afterAdding_returnsOneFeedback() {

        FeedbackRequest request = new FeedbackRequest();
        request.customerId = customerId;
        request.message = "Excellent service";

        feedbackService.addFeedback(request);

        ResponseEntity<List<FeedbackResponse>> response =
                feedbackService.getAllFeedback();

        List<FeedbackResponse> body = response.getBody();

        assertNotNull(body);
        assertEquals(1, body.size());
    }



    @Test
    public void getFeedback_existingId_returns200() {

        FeedbackRequest request = new FeedbackRequest();
        request.customerId = customerId;
        request.message = "Excellent service";

        ResponseEntity<FeedbackResponse> created =
                feedbackService.addFeedback(request);

        FeedbackResponse body = created.getBody();

        assertNotNull(body);

        String id = body.feedbackId;

        ResponseEntity<FeedbackResponse> response =
                feedbackService.getFeedback(id);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    public void getFeedback_existingId_returnsBody() {

        FeedbackRequest request = new FeedbackRequest();
        request.customerId = customerId;
        request.message = "Excellent service";

        ResponseEntity<FeedbackResponse> created =
                feedbackService.addFeedback(request);

        FeedbackResponse body = created.getBody();

        assertNotNull(body);

        String id = body.feedbackId;

        ResponseEntity<FeedbackResponse> response =
                feedbackService.getFeedback(id);

        assertNotNull(response.getBody());
    }

    @Test
    public void getFeedback_unknownId_returns404() {

        ResponseEntity<FeedbackResponse> response =
                feedbackService.getFeedback("99");

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    public void getFeedback_unknownId_doesNotThrow() {

        assertDoesNotThrow(() ->
                feedbackService.getFeedback("99"));
    }
}