package com.example.PractisingReadingRequest.service;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.Unirest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

// #930: posts an alert to my own Slack Incoming Webhook.
// The webhook URL comes from the SLACK_WEBHOOK_URL environment variable, never from the code.
@Service
public class SlackService {

    private static final Logger log = LoggerFactory.getLogger(SlackService.class);

    private final String webhookUrl;
    private final JsonMapper jsonMapper;

    public SlackService(@Value("${slack.webhook-url:}") String webhookUrl, JsonMapper jsonMapper) {
        this.webhookUrl = webhookUrl;
        this.jsonMapper = jsonMapper;
    }

    public void sendUrgentAlert(String from, String subject) {
        String text = ":rotating_light: Urgent email from " + from + ": " + subject;

        if (webhookUrl == null || webhookUrl.isBlank()) {
            log.warn("SLACK_WEBHOOK_URL is not set, Slack alert NOT sent: {}", text);
            return;
        }

        // The JSON mapper escapes quotes etc. in the subject, so the body is always valid JSON
        String body = jsonMapper.writeValueAsString(Map.of("text", text));

        HttpResponse<String> response = Unirest.post(webhookUrl)
                .header("Content-Type", "application/json")
                .body(body)
                .asString();

        // Slack answers 200 with body "ok" when it accepted the message
        if (response.getStatus() == 200) {
            log.info("Slack alert sent: {}", text);
        } else {
            log.error("Slack alert failed: HTTP {} {}", response.getStatus(), response.getBody());
        }
    }
}
