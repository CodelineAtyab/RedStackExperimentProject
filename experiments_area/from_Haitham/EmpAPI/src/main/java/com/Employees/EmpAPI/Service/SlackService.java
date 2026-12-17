package com.Employees.EmpAPI.Service;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.Unirest;
import kong.unirest.core.UnirestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Service
public class SlackService {
    private final ObjectMapper objectMapper;
    private final String webhookUrl;

    public SlackService(ObjectMapper objectMapper, @Value("${SLACK_WEBHOOK_URL:}") String webhookUrl) {
        this.objectMapper = objectMapper;
        this.webhookUrl = webhookUrl;
    }

    public void sendAlert(String from, String subject) {
        if (webhookUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "SLACK_WEBHOOK_URL is missing");
        }
        String text = ":rotating_light: Urgent email from " + from + ": " + subject;
        String escaped = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        String json = objectMapper.writeValueAsString(Map.of("text", escaped,
                "unfurl_links", false, "unfurl_media", false));
        try {
            HttpResponse<String> response = Unirest.post(webhookUrl)
                    .header("Content-Type", "application/json")
                    .body(json)
                    .asString();
            if (response.getStatus() != 200 || !"ok".equals(response.getBody().trim())) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Slack rejected the alert");
            }
        } catch (UnirestException ex) {
            // The original exception can contain the private webhook URL.
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Slack request failed");
        }
    }
}
