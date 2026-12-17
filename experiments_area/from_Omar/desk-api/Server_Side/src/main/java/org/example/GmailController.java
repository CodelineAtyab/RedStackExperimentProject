package org.example;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GmailController {

    private final GmailService gmailService;

    public GmailController(GmailService gmailService) {
        this.gmailService = gmailService;
    }

    @GetMapping("/gmail/urgent")
    public List<UrgentEmailResult> urgent(
            @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient client) throws JsonProcessingException {
        String accessToken = client.getAccessToken().getTokenValue();
        return gmailService.checkInbox(accessToken);
    }
}