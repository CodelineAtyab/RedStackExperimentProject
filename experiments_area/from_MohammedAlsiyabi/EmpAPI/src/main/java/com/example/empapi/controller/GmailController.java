package com.example.empapi.controller;

import com.example.empapi.dto.EmailCheckResponse;
import com.example.empapi.dto.GmailMessage;
import com.example.empapi.service.GmailService;
import com.example.empapi.service.SlackService;
import com.example.empapi.service.UrgencyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/gmail")
public class GmailController {
    private static final Logger log = LoggerFactory.getLogger(GmailController.class);
    private static final int EMAILS_TO_CHECK = 10;

    private final GmailService gmailService;
    private final UrgencyService urgencyService;
    private final SlackService slackService;

    public GmailController(GmailService gmailService, UrgencyService urgencyService, SlackService slackService) {
        this.gmailService = gmailService;
        this.urgencyService = urgencyService;
        this.slackService = slackService;
    }

    @GetMapping("/urgent")
    public ResponseEntity<List<EmailCheckResponse>> checkUrgentEmails(
            @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient authorizedClient) {
        String accessToken = authorizedClient.getAccessToken().getTokenValue();

        List<String> messageIds = gmailService.getNewestInboxMessageIds(accessToken, EMAILS_TO_CHECK);
        List<EmailCheckResponse> results = new ArrayList<>();
        int alertsSent = 0;

        for (String messageId : messageIds) {
            GmailMessage message = gmailService.getMessage(accessToken, messageId);
            String matched = urgencyService.findUrgentWord(message.subject, message.snippet);
            boolean urgent = matched != null;

            if (urgent && slackService.sendUrgentEmailAlert(message.from, message.subject)) {
                alertsSent++;
            }
            results.add(new EmailCheckResponse(message.from, message.subject, urgent, matched));
        }

        log.info("GET /gmail/urgent - checked {} emails, sent {} Slack alerts", results.size(), alertsSent);
        return ResponseEntity.ok(results);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleGmailError(IllegalStateException e) {
        log.warn("GET /gmail/urgent - {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(e.getMessage());
    }
}
