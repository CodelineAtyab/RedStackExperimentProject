package com.example.empapi.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UrgencyServiceTest {
    private final UrgencyService urgencyService = new UrgencyService();

    @Test
    void pleaseReplyAsapIsUrgent() {
        assertEquals("ASAP", urgencyService.findUrgentWord("Please reply ASAP"));
    }

    @Test
    void urgentInvoiceIsUrgent() {
        assertEquals("URGENT", urgencyService.findUrgentWord("URGENT: invoice"));
    }

    @Test
    void urgentlyIsNotUrgent() {
        assertNull(urgencyService.findUrgentWord("This is not urgently needed"));
    }

    @Test
    void lunchOnThursdayIsNotUrgent() {
        assertNull(urgencyService.findUrgentWord("Lunch on Thursday?"));
    }

    @Test
    void urgentWordOnlyInSnippetIsFound() {
        assertEquals("action required", urgencyService.findUrgentWord("Account update", "Hi, action required by Friday"));
    }

    @Test
    void subjectIsCheckedBeforeSnippet() {
        assertEquals("Immediately", urgencyService.findUrgentWord("Immediately call me", "deadline today"));
    }

    @Test
    void missingSubjectAndSnippetAreNotUrgent() {
        assertNull(urgencyService.findUrgentWord(null, ""));
    }
}
