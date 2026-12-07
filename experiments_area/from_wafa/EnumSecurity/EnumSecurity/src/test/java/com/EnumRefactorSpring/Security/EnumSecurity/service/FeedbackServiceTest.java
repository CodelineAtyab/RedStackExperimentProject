package com.EnumRefactorSpring.Security.EnumSecurity.service;

import com.EnumRefactorSpring.Security.EnumSecurity.dto.CustomerRequest;
import com.EnumRefactorSpring.Security.EnumSecurity.dto.CustomerResponse;
import com.EnumRefactorSpring.Security.EnumSecurity.dto.FeedbackRequest;
import com.EnumRefactorSpring.Security.EnumSecurity.dto.FeedbackResponse;
import com.EnumRefactorSpring.Security.EnumSecurity.enums.FeedbackType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FeedbackServiceTest {

    private FeedbackService feedbackService;
    private String customerId;

    @BeforeEach
    public void setUp() {

        CustomerService customerService = new CustomerService();
        feedbackService = new FeedbackService();

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        CustomerResponse response =
                customerService.addCustomer(request);

        assertNotNull(response);

        customerId = response.customerId;
    }

    @Test
    public void addFeedback_validFeedback_generatesId() {

        FeedbackRequest request = new FeedbackRequest();
        request.message = "Excellent service";
        request.type = FeedbackType.PRAISE;

        FeedbackResponse response =
                feedbackService.addFeedback(customerId, request);

        assertNotNull(response);
        assertNotNull(response.feedbackId);
    }

    @Test
    public void addFeedback_validFeedback_returnsBody() {

        FeedbackRequest request = new FeedbackRequest();
        request.message = "Excellent service";
        request.type = FeedbackType.PRAISE;

        FeedbackResponse response =
                feedbackService.addFeedback(customerId, request);

        assertNotNull(response);
        assertEquals("Excellent service", response.message);
    }

    @Test
    public void addFeedback_validFeedback_returnsSuccess() {

        FeedbackRequest request = new FeedbackRequest();
        request.message = "Excellent service";
        request.type = FeedbackType.PRAISE;

        FeedbackResponse response =
                feedbackService.addFeedback(customerId, request);

        assertNotNull(response);
        assertEquals("Created", response.status);
    }

    @Test
    public void addFeedback_validFeedback_returnsCustomerId() {

        FeedbackRequest request = new FeedbackRequest();
        request.message = "Excellent service";
        request.type = FeedbackType.PRAISE;

        FeedbackResponse response =
                feedbackService.addFeedback(customerId, request);

        assertNotNull(response);
        assertEquals(customerId, response.customerId);
    }

    @Test
    public void getAllFeedback_emptyList_returnsEmptyList() {

        List<FeedbackResponse> response =
                feedbackService.getAllFeedback();

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    public void getAllFeedback_afterAdding_returnsOneFeedback() {

        FeedbackRequest request = new FeedbackRequest();
        request.message = "Excellent service";
        request.type = FeedbackType.PRAISE;

        feedbackService.addFeedback(customerId, request);

        List<FeedbackResponse> response =
                feedbackService.getAllFeedback();

        assertNotNull(response);
        assertEquals(1, response.size());
    }

    @Test
    public void getFeedback_existingId_returnsFeedback() {

        FeedbackRequest request = new FeedbackRequest();
        request.message = "Excellent service";
        request.type = FeedbackType.PRAISE;

        FeedbackResponse created =
                feedbackService.addFeedback(customerId, request);

        assertNotNull(created);

        String id = created.feedbackId;

        FeedbackResponse response =
                feedbackService.getFeedback(id);

        assertNotNull(response);
        assertEquals(id, response.feedbackId);
    }

    @Test
    public void getFeedback_existingId_returnsBody() {

        FeedbackRequest request = new FeedbackRequest();
        request.message = "Excellent service";
        request.type = FeedbackType.PRAISE;

        FeedbackResponse created =
                feedbackService.addFeedback(customerId, request);

        assertNotNull(created);

        String id = created.feedbackId;

        FeedbackResponse response =
                feedbackService.getFeedback(id);

        assertNotNull(response);
        assertEquals("Excellent service", response.message);
    }

    @Test
    public void getFeedback_unknownId_returnsNull() {

        FeedbackResponse response =
                feedbackService.getFeedback("99");

        assertNull(response);
    }

    @Test
    public void getFeedback_unknownId_doesNotThrow() {

        assertDoesNotThrow(() ->
                feedbackService.getFeedback("99"));
    }

    @Test
    public void addFeedback_praiseType_returnsPraise() {

        FeedbackRequest request = new FeedbackRequest();
        request.message = "Excellent service";
        request.type = FeedbackType.PRAISE;

        FeedbackResponse response =
                feedbackService.addFeedback(customerId, request);

        assertNotNull(response);
        assertEquals(FeedbackType.PRAISE, response.type);
    }

    @Test
    public void addFeedback_complainType_returnsComplain() {

        FeedbackRequest request = new FeedbackRequest();
        request.message = "Slow service";
        request.type = FeedbackType.COMPLAIN;

        FeedbackResponse response =
                feedbackService.addFeedback(customerId, request);

        assertNotNull(response);
        assertEquals(FeedbackType.COMPLAIN, response.type);
    }

    @Test
    public void addFeedback_suggestionType_returnsSuggestion() {

        FeedbackRequest request = new FeedbackRequest();
        request.message = "Improve the service";
        request.type = FeedbackType.SUGGESTION;

        FeedbackResponse response =
                feedbackService.addFeedback(customerId, request);

        assertNotNull(response);
        assertEquals(FeedbackType.SUGGESTION, response.type);
    }
}