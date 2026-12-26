package com.example.authentication_demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import kong.unirest.Unirest;

@RestController
public class AuthenticationDemoController {

    @Value("${slack.webhook.url}")
    private String slackWebhookUrl;
    @GetMapping("/hello")
    public String printText(){
        return "Hello! You have accessed the endpoint.";

    }

    @GetMapping("/me")
    public Map<String, String> getCurrentUser(@AuthenticationPrincipal OAuth2User principal) {

        return Map.of(
                "name", principal.getAttribute("name"),
                "email", principal.getAttribute("email")
        );
    }

    @GetMapping("/gmail/urgent")
    public List<Map<String, Object>> getGmailMessages(
            @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient authorizedClient) {

        String accessToken = authorizedClient.getAccessToken().getTokenValue();

        RestClient client = RestClient.create();

        JsonNode messagesResponse = client.get()
                .uri("https://gmail.googleapis.com/gmail/v1/users/me/messages?maxResults=10&labelIds=INBOX")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(JsonNode.class);

        List<Map<String, Object>> emails = new ArrayList<>();
        Pattern urgentPattern = Pattern.compile(
                "(?i)\\b(urgent|asap|immediately|action required|deadline today)\\b"
        );
        for (JsonNode message : messagesResponse.path("messages")) {

            String messageId = message.path("id").asText();

            JsonNode details = client.get()
                    .uri("https://gmail.googleapis.com/gmail/v1/users/me/messages/{id}?format=metadata&metadataHeaders=From&metadataHeaders=Subject", messageId)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .body(JsonNode.class);


            String from = "";
            String subject = "";

            for (JsonNode header : details.path("payload").path("headers")) {

                String headerName = header.path("name").asText();

                if (headerName.equalsIgnoreCase("From")) {
                    from = header.path("value").asText();
                }

                if (headerName.equalsIgnoreCase("Subject")) {
                    subject = header.path("value").asText();
                }
            }
            String snippet = details.path("snippet").asText();

            boolean isUrgent = urgentPattern.matcher(subject + " " + snippet).find();

            emails.add(Map.of(
                    "from", from,
                    "subject", subject,
                    "snippet", snippet,
                    "urgent", String.valueOf(isUrgent)
            ));

            if (isUrgent) {
                sendSlackAlert(
                        "Urgent email detected!\nFrom: " + from +
                                "\nSubject: " + subject
                );
            }
        }
        return emails;
    }

    private void sendSlackAlert(String message) {

        Unirest.post(slackWebhookUrl)
                .header("Content-Type", "application/json")
                .body(Map.of("text", message))
                .asString();
    }
}
