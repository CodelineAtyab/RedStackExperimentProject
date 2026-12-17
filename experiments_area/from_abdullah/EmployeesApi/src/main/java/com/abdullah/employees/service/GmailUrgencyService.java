package com.abdullah.employees.service;

import jakarta.annotation.PreDestroy;
import kong.unirest.core.HttpResponse;
import kong.unirest.core.Unirest;
import kong.unirest.core.UnirestException;
import kong.unirest.core.UnirestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
@Profile("google")
public class GmailUrgencyService {

    private static final int INBOX_LIMIT = 10;
    private static final Pattern URGENCY = Pattern.compile(
            "(?i)\\b(urgent|asap|immediately|action required|deadline today)\\b");
    private static final String GMAIL_MESSAGES = "https://gmail.googleapis.com/gmail/v1/users/me/messages";

    private final JsonMapper json;
    private final String messagesUrl;
    private final String webhookUrl;
    private final UnirestInstance http = Unirest.spawnInstance();

    @Autowired
    public GmailUrgencyService(JsonMapper json, @Value("${alerts.slack-webhook-url}") String webhookUrl) {
        this(json, GMAIL_MESSAGES, slackUrl(webhookUrl));
    }

    GmailUrgencyService(JsonMapper json, String messagesUrl, String webhookUrl) {
        this.json = json;
        this.messagesUrl = messagesUrl;
        this.webhookUrl = webhookUrl;
        http.config().connectTimeout(5000).requestTimeout(10000).followRedirects(false);
    }

    public List<CheckedEmail> checkInbox(String accessToken) {
        if (webhookUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Slack alerts are not configured.");
        }
        try {
            String bearer = "Bearer " + accessToken;
            JsonNode inbox = readGmail(http.get(messagesUrl)
                    .header("Authorization", bearer)
                    .queryString("labelIds", "INBOX")
                    .queryString("maxResults", INBOX_LIMIT)
                    .asString());

            List<CheckedEmail> checked = new ArrayList<>();
            for (JsonNode entry : inbox.path("messages")) {
                if (checked.size() == INBOX_LIMIT) {
                    break;
                }
                JsonNode message = readGmail(http.get(messagesUrl + "/{id}")
                        .routeParam("id", entry.path("id").asText())
                        .header("Authorization", bearer)
                        .queryString("format", "full")
                        .queryString("fields", "snippet,payload(headers)")
                        .asString());
                JsonNode headers = message.path("payload").path("headers");
                checked.add(classify(header(headers, "From"), header(headers, "Subject"),
                        message.path("snippet").asText("")));
            }
            checked.stream().filter(CheckedEmail::urgent).forEach(this::sendAlert);
            return List.copyOf(checked);
        } catch (UnirestException | JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Gmail or Slack could not complete the request.");
        }
    }

    private JsonNode readGmail(HttpResponse<String> response) {
        if (response.getStatus() == 401 || response.getStatus() == 403) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Sign in with Google again and grant Gmail read access.");
        }
        if (response.getStatus() != 200) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Gmail could not complete the request.");
        }
        return json.readTree(response.getBody());
    }

    private static String header(JsonNode headers, String name) {
        for (JsonNode header : headers) {
            if (name.equalsIgnoreCase(header.path("name").asText())) {
                return header.path("value").asText("");
            }
        }
        return "";
    }

    static CheckedEmail classify(String from, String subject, String snippet) {
        var matcher = URGENCY.matcher(subject + " " + snippet);
        boolean urgent = matcher.find();
        return new CheckedEmail(from, subject, urgent, urgent ? matcher.group() : null);
    }

    private void sendAlert(CheckedEmail email) {
        String text = ":rotating_light: Urgent email from " + email.from() + ": " + email.subject();
        String payload = json.writeValueAsString(Map.of(
                "text", text, "mrkdwn", false, "unfurl_links", false, "unfurl_media", false));
        var response = http.post(webhookUrl).header("Content-Type", "application/json").body(payload).asString();
        if (response.getStatus() != 200 || !"ok".equals(response.getBody() == null ? "" : response.getBody().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Slack could not deliver an alert.");
        }
    }

    private static String slackUrl(String value) {
        if (value.isBlank()) {
            return "";
        }
        try {
            URI uri = URI.create(value);
            if ("https".equals(uri.getScheme()) && "hooks.slack.com".equals(uri.getHost())
                    && uri.getUserInfo() == null && uri.getPath().startsWith("/services/")) {
                return value;
            }
        } catch (IllegalArgumentException exception) {
            // Configuration errors must not include the webhook secret.
        }
        throw new IllegalArgumentException("SLACK_WEBHOOK_URL must be a Slack Incoming Webhook.");
    }

    @PreDestroy
    void close() {
        http.close();
    }

    public record CheckedEmail(String from, String subject, boolean urgent, String matched) {}
}
