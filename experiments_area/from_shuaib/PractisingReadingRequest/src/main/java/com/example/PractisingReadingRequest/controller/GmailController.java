package com.example.PractisingReadingRequest.controller;

import com.example.PractisingReadingRequest.dto.EmailCheckResult;
import com.example.PractisingReadingRequest.dto.GmailApi;
import com.example.PractisingReadingRequest.service.GmailService;
import com.example.PractisingReadingRequest.service.SlackService;
import com.example.PractisingReadingRequest.service.UrgencyChecker;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

// #930 Part 2: check the 10 newest INBOX emails and alert on Slack for urgent ones
@RestController
public class GmailController {

    private final GmailService gmailService;
    private final UrgencyChecker urgencyChecker;
    private final SlackService slackService;

    public GmailController(GmailService gmailService, UrgencyChecker urgencyChecker, SlackService slackService) {
        this.gmailService = gmailService;
        this.urgencyChecker = urgencyChecker;
        this.slackService = slackService;
    }

    @GetMapping("/gmail/urgent")
    public ResponseEntity<List<EmailCheckResult>> checkUrgent(
            // Spring gives us the "google" client that the signed-in user authorized,
            // which holds the access token Google issued for this user.
            @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient googleClient) {

        String accessToken = googleClient.getAccessToken().getTokenValue();
        List<GmailApi.Message> messages = gmailService.latestInboxMessages(accessToken);

        List<EmailCheckResult> results = new ArrayList<>();
        for (GmailApi.Message message : messages) {
            String from = GmailService.header(message, "From");
            String subject = GmailService.header(message, "Subject");
            String snippet = message.snippet() == null ? "" : message.snippet();

            String matched = urgencyChecker.findUrgentWord(subject + " " + snippet);
            if (matched != null) {
                slackService.sendUrgentAlert(from, subject); // one Slack message per urgent email
            }
            results.add(new EmailCheckResult(from, subject, matched));
        }
        return ResponseEntity.ok(results);
    }
}
