package com.reddesk.desk_api.service;

import kong.unirest.core.Unirest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads recent Gmail INBOX messages (read-only), checks them for urgency,
 * and sends Slack alerts via Incoming Webhook using Unirest.
 */
@Service
public class GmailUrgentService {

    public static final Pattern URGENCY_PATTERN = Pattern.compile(
            "(?i)\\b(urgent|asap|immediately|action required|deadline today)\\b"
    );

    private static final String GMAIL_API_BASE = "https://gmail.googleapis.com/gmail/v1/users/me";
    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;
    private final String slackWebhookUrl;

    public GmailUrgentService(
            RestClient.Builder restClientBuilder,
            @Value("${slack.webhook.url:}") String slackWebhookUrl) {
        this.restClient = restClientBuilder.baseUrl(GMAIL_API_BASE).build();
        this.slackWebhookUrl = slackWebhookUrl;
    }

    public record UrgentEmailResult(String from, String subject, boolean urgent, String matched) {}

    /**
     * Fetches the 10 most recent INBOX messages, checks each for urgency,
     * and posts a Slack alert for each urgent email.
     */
    @SuppressWarnings("unchecked")
    public List<UrgentEmailResult> checkInboxAndAlert(String accessToken) {
        Map<String, Object> listResponse = restClient.get()
                .uri("/messages?labelIds=INBOX&maxResults=10")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(MAP_TYPE);

        if (listResponse == null || !(listResponse.get("messages") instanceof List<?> messageRefs)) {
            return List.of();
        }

        List<UrgentEmailResult> results = new ArrayList<>();
        for (Object refObj : messageRefs) {
            if (!(refObj instanceof Map<?, ?> refMap)) {
                continue;
            }
            Object idObj = refMap.get("id");
            if (idObj == null) {
                continue;
            }
            String messageId = idObj.toString();
            Map<String, Object> message = restClient.get()
                    .uri("/messages/{id}?format=metadata&metadataHeaders=From&metadataHeaders=Subject", messageId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .body(MAP_TYPE);

            if (message == null) {
                continue;
            }

            String from = extractHeader(message, "From");
            String subject = extractHeader(message, "Subject");
            String snippet = message.get("snippet") != null ? message.get("snippet").toString() : "";

            UrgentEmailResult result = evaluateEmail(from, subject, snippet);
            results.add(result);

            if (result.urgent()) {
                sendSlackAlert(result.from(), result.subject());
            }
        }
        return results;
    }

    /**
     * Evaluates a single email's subject and snippet against the urgency regex.
     */
    public UrgentEmailResult evaluateEmail(String from, String subject, String snippet) {
        String safeFrom = from != null ? from : "";
        String safeSubject = subject != null ? subject : "";
        String safeSnippet = snippet != null ? snippet : "";

        String textToCheck = safeSubject + " " + safeSnippet;
        Matcher matcher = URGENCY_PATTERN.matcher(textToCheck);
        if (matcher.find()) {
            return new UrgentEmailResult(safeFrom, safeSubject, true, matcher.group(1));
        }
        return new UrgentEmailResult(safeFrom, safeSubject, false, null);
    }

    protected void sendSlackAlert(String from, String subject) {
        if (slackWebhookUrl == null || slackWebhookUrl.isBlank()) {
            return;
        }
        String text = ":rotating_light: Urgent email from " + from + ": " + subject;
        String jsonBody = "{\"text\":\"" + escapeJson(text) + "\"}";
        Unirest.post(slackWebhookUrl)
                .header("Content-Type", "application/json")
                .body(jsonBody)
                .asEmpty();
    }

    @SuppressWarnings("unchecked")
    private static String extractHeader(Map<String, Object> message, String headerName) {
        Object payloadObj = message.get("payload");
        if (!(payloadObj instanceof Map<?, ?> payload)) {
            return "";
        }
        Object headersObj = payload.get("headers");
        if (!(headersObj instanceof List<?> headers)) {
            return "";
        }
        for (Object headerObj : headers) {
            if (headerObj instanceof Map<?, ?> header) {
                Object name = header.get("name");
                if (name != null && headerName.equalsIgnoreCase(name.toString())) {
                    Object value = header.get("value");
                    return value != null ? value.toString() : "";
                }
            }
        }
        return "";
    }

    private static String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}
