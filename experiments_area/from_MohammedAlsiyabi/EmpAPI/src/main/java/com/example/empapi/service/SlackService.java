package com.example.empapi.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import kong.unirest.core.HttpResponse;
import kong.unirest.core.Unirest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SlackService {
    private static final Logger log = LoggerFactory.getLogger(SlackService.class);

    @Value("${SLACK_WEBHOOK_URL:}")
    private String webhookUrl;

    @Autowired
    private ObjectMapper objectMapper;

    public boolean sendUrgentEmailAlert(String from, String subject) {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            log.warn("SLACK_WEBHOOK_URL is not set, so no Slack alert was sent");
            return false;
        }

        String json;
        try {
            json = objectMapper.writeValueAsString(Map.of("text", buildMessage(from, subject)));
        } catch (JsonProcessingException e) {
            log.warn("Could not build the Slack message", e);
            return false;
        }

        HttpResponse<String> response = Unirest.post(webhookUrl)
                .header("Content-Type", "application/json")
                .body(json)
                .asString();

        if (response.getStatus() == 200) {
            log.info("Slack alert sent");
            return true;
        }
        log.warn("Slack alert failed with status {}", response.getStatus());
        return false;
    }

    public String buildMessage(String from, String subject) {
        return ":rotating_light: Urgent email from " + escapeForSlack(from) + ": " + escapeForSlack(subject);
    }

    private String escapeForSlack(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
