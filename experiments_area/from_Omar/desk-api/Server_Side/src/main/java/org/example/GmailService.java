package org.example;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kong.unirest.core.HttpResponse;
import kong.unirest.core.Unirest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class GmailService {

    private static final String GMAIL_URL = "https://gmail.googleapis.com/gmail/v1/users/me/messages";

    // (?i) = ignore upper/lower case, \b = whole words only
    private static final Pattern URGENT_PATTERN =
            Pattern.compile("(?i)\\b(urgent|asap|immediately|action required|deadline today)\\b");

    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${SLACK_WEBHOOK_URL}")
    private String slackWebhookUrl;

    public List<UrgentEmailResult> checkInbox(String accessToken) throws JsonProcessingException {
        List<UrgentEmailResult> results = new ArrayList<>();

        // 1. Get the 10 newest messages in the INBOX
        HttpResponse<String> listResponse = Unirest.get(GMAIL_URL + "?labelIds=INBOX&maxResults=10")
                .header("Authorization", "Bearer " + accessToken)
                .asString();

        if (listResponse.getStatus() != 200) {
            throw new RuntimeException("Gmail error: " + listResponse.getStatus() + " " + listResponse.getBody());
        }

        JsonNode messages = mapper.readTree(listResponse.getBody()).get("messages");
        if (messages == null) {
            return results; // inbox is empty
        }

        for (JsonNode message : messages) {
            String id = message.get("id").asText();

            // 2. Get From, Subject and snippet of this message
            HttpResponse<String> messageResponse = Unirest.get(GMAIL_URL + "/" + id
                            + "?format=metadata&metadataHeaders=From&metadataHeaders=Subject")
                    .header("Authorization", "Bearer " + accessToken)
                    .asString();

            JsonNode email = mapper.readTree(messageResponse.getBody());

            String from = "";
            String subject = "";
            for (JsonNode header : email.get("payload").get("headers")) {
                String name = header.get("name").asText();
                String value = header.get("value").asText();
                if (name.equals("From")) {
                    from = value;
                }
                if (name.equals("Subject")) {
                    subject = value;
                }
            }
            String snippet = email.get("snippet").asText();

            // 3. Check Subject + snippet with the regex
            Matcher matcher = URGENT_PATTERN.matcher(subject + " " + snippet);
            boolean urgent = matcher.find();
            String matched = null;
            if (urgent) {
                matched = matcher.group();
                sendSlackAlert(from, subject); // 4. one Slack message per urgent email
            }

            results.add(new UrgentEmailResult(from, subject, urgent, matched));
        }

        return results;
    }

    private void sendSlackAlert(String from, String subject) throws JsonProcessingException {
        String text = ":rotating_light: Urgent email from " + from + ": " + subject;
        String body = mapper.writeValueAsString(Map.of("text", text));

        HttpResponse<String> response = Unirest.post(slackWebhookUrl)
                .header("Content-Type", "application/json")
                .body(body)
                .asString();

        System.out.println("Slack response: " + response.getStatus() + " " + response.getBody());
    }
}