package com.reddesk.desk_api;

import com.reddesk.desk_api.service.GmailUrgentService;
import com.reddesk.desk_api.service.GmailUrgentService.UrgentEmailResult;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;

class GmailUrgentServiceTest {

    private final GmailUrgentService service = new GmailUrgentService(RestClient.builder(), "");

    @Test
    void regexRequiredChecks() {
        assertTrue(service.evaluateEmail("a@example.com", "Please reply ASAP", "").urgent());
        assertTrue(service.evaluateEmail("a@example.com", "URGENT: invoice", "").urgent());
        assertFalse(service.evaluateEmail("a@example.com", "This is not urgently needed", "").urgent());
        assertFalse(service.evaluateEmail("a@example.com", "Lunch on Thursday?", "").urgent());
    }

    @Test
    void workedExampleEmailsMatchExpectedResults() {
        UrgentEmailResult boss = service.evaluateEmail(
                "boss@example.com",
                "Server down",
                "Please fix this ASAP, customers are waiting"
        );
        assertTrue(boss.urgent());
        assertEquals("ASAP", boss.matched());

        UrgentEmailResult news = service.evaluateEmail(
                "news@example.com",
                "Weekly digest",
                "Here is what happened this week"
        );
        assertFalse(news.urgent());
        assertNull(news.matched());

        UrgentEmailResult hr = service.evaluateEmail(
                "hr@example.com",
                "ACTION REQUIRED: sign your contract",
                "The deadline is Friday"
        );
        assertTrue(hr.urgent());
        assertEquals("ACTION REQUIRED", hr.matched());
    }
}
