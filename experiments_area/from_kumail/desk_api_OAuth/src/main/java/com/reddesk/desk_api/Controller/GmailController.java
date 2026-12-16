package com.reddesk.desk_api.Controller;

import com.reddesk.desk_api.service.GmailUrgentService;
import com.reddesk.desk_api.service.GmailUrgentService.UrgentEmailResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes read-only Gmail endpoints for the signed-in Google OAuth2 user.
 */
@RestController
public class GmailController {

    private final GmailUrgentService gmailUrgentService;

    public GmailController(GmailUrgentService gmailUrgentService) {
        this.gmailUrgentService = gmailUrgentService;
    }

    /**
     * Checks the signed-in user's 10 most recent INBOX emails for urgency and alerts Slack.
     */
    @GetMapping("/gmail/urgent")
    public ResponseEntity<List<UrgentEmailResult>> getUrgentEmails(
            @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient authorizedClient) {
        if (authorizedClient == null || authorizedClient.getAccessToken() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String accessToken = authorizedClient.getAccessToken().getTokenValue();
        return ResponseEntity.ok(gmailUrgentService.checkInboxAndAlert(accessToken));
    }
}
