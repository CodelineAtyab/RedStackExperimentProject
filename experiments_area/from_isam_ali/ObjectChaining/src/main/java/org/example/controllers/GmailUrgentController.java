package org.example.controllers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import kong.unirest.core.Unirest;

@RestController
public class GmailUrgentController {

    // Team-default urgency regex: case-insensitive (?i), whole words only (\b ... \b).
    private static final Pattern URGENT =
            Pattern.compile("(?i)\\b(urgent|asap|immediately|action required|deadline today)\\b");

    private static final String GMAIL =
            "https://gmail.googleapis.com/gmail/v1/users/me/messages";

    private final ObjectMapper mapper = new ObjectMapper();

    // Slack Incoming Webhook URL, read from .env (never hard-coded).
    @Value("${SLACK_WEBHOOK_URL}")
    private String slackWebhook;

    @GetMapping("/gmail/urgent")
    public List<Map<String, Object>> urgent(
            @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient client) throws Exception {

        // The access token Spring already obtained for the signed-in user.
        String token = client.getAccessToken().getTokenValue();

        // 1) List the 10 most recent INBOX messages (ids only).
        String listJson = Unirest.get(GMAIL)
                .header("Authorization", "Bearer " + token)
                .queryString("labelIds", "INBOX")
                .queryString("maxResults", 10)
                .asString()
                .getBody();
        JsonNode messages = mapper.readTree(listJson).get("messages");

        List<Map<String, Object>> results = new ArrayList<>();
        if (messages == null) return results; // empty inbox

        for (JsonNode m : messages) {
            String id = m.get("id").asText();

            // 2) Fetch From, Subject and snippet for this one message.
            String msgJson = Unirest.get(GMAIL + "/" + id)
                    .header("Authorization", "Bearer " + token)
                    .queryString("format", "metadata")
                    .asString()
                    .getBody();
            JsonNode msg = mapper.readTree(msgJson);

            String from    = header(msg, "From");
            String subject = header(msg, "Subject");
            String snippet = msg.path("snippet").asText("");

            // 3) Urgency = regex match on Subject + snippet.
            Matcher matcher = URGENT.matcher(subject + " " + snippet);
            boolean urgent  = matcher.find();
            String matched  = urgent ? matcher.group() : null;

            // 4) One Slack alert per urgent email.
            if (urgent && slackWebhook != null && !slackWebhook.isBlank()) {
                String payload = mapper.writeValueAsString(Map.of(
                        "text", ":rotating_light: Urgent email from " + from + ": " + subject));
                Unirest.post(slackWebhook)
                        .header("Content-Type", "application/json")
                        .body(payload)
                        .asString();
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("from", from);
            row.put("subject", subject);
            row.put("urgent", urgent);
            row.put("matched", matched);
            results.add(row);
        }
        return results;
    }

    // Pulls one header value (e.g. "From", "Subject") out of the Gmail message payload.
    private String header(JsonNode msg, String name) {
        for (JsonNode h : msg.path("payload").path("headers")) {
            if (name.equalsIgnoreCase(h.path("name").asText())) {
                return h.path("value").asText();
            }
        }
        return "";
    }
}