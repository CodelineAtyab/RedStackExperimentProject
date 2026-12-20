package com.example.PractisingReadingRequest.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

// #930: the four regex checks from the ticket (no Spring, no Gmail needed)
class UrgencyCheckerTest {

    private final UrgencyChecker checker = new UrgencyChecker();

    @Test
    void asapIsUrgent() {
        assertEquals("ASAP", checker.findUrgentWord("Please reply ASAP"));
    }

    @Test
    void upperCaseUrgentIsUrgent() {
        assertEquals("URGENT", checker.findUrgentWord("URGENT: invoice"));
    }

    @Test
    void urgentlyIsNotUrgent() {
        assertNull(checker.findUrgentWord("This is not urgently needed"));
    }

    @Test
    void lunchIsNotUrgent() {
        assertNull(checker.findUrgentWord("Lunch on Thursday?"));
    }

    @Test
    void actionRequiredIsUrgent() {
        assertEquals("ACTION REQUIRED",
                checker.findUrgentWord("ACTION REQUIRED: sign your contract The deadline is Friday"));
    }
}
