package com.example.empapi.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SlackServiceTest {
    private final SlackService slackService = new SlackService();

    @Test
    void messageHasTheTicketFormat() {
        assertEquals(":rotating_light: Urgent email from boss@example.com: Server down",
                slackService.buildMessage("boss@example.com", "Server down"));
    }

    @Test
    void angleBracketsInFromAreEscapedForSlack() {
        assertEquals(":rotating_light: Urgent email from Boss &lt;boss@example.com&gt;: Q&amp;A ASAP",
                slackService.buildMessage("Boss <boss@example.com>", "Q&A ASAP"));
    }
}
