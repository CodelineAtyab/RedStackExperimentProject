package com.example.empapi.service;

import com.example.empapi.dto.GmailMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kong.unirest.core.HttpResponse;
import kong.unirest.core.Unirest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class GmailService {
    private static final String GMAIL_MESSAGES_URL = "https://gmail.googleapis.com/gmail/v1/users/me/messages";

    @Autowired
    private ObjectMapper objectMapper;

    public List<String> getNewestInboxMessageIds(String accessToken, int count) {
        HttpResponse<String> response = Unirest.get(GMAIL_MESSAGES_URL)
                .header("Authorization", "Bearer " + accessToken)
                .queryString("labelIds", "INBOX")
                .queryString("maxResults", count)
                .asString();
        JsonNode root = readJson(response, "list messages");

        List<String> ids = new ArrayList<>();
        for (JsonNode message : root.path("messages")) {
            ids.add(message.path("id").asText());
        }
        return ids;
    }

    public GmailMessage getMessage(String accessToken, String messageId) {
        HttpResponse<String> response = Unirest.get(GMAIL_MESSAGES_URL + "/{id}")
                .routeParam("id", messageId)
                .header("Authorization", "Bearer " + accessToken)
                .queryString("format", "metadata")
                .queryString("metadataHeaders", "From")
                .queryString("metadataHeaders", "Subject")
                .asString();
        JsonNode root = readJson(response, "get message " + messageId);

        String from = "";
        String subject = "";
        for (JsonNode header : root.path("payload").path("headers")) {
            String name = header.path("name").asText();
            if (name.equalsIgnoreCase("From")) {
                from = header.path("value").asText();
            } else if (name.equalsIgnoreCase("Subject")) {
                subject = header.path("value").asText();
            }
        }
        String snippet = HtmlUtils.htmlUnescape(root.path("snippet").asText(""));
        return new GmailMessage(from, subject, snippet);
    }

    private JsonNode readJson(HttpResponse<String> response, String action) {
        if (response.getStatus() != 200) {
            throw new IllegalStateException("Gmail API could not " + action + " (HTTP " + response.getStatus() + ")");
        }
        try {
            return objectMapper.readTree(response.getBody());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Gmail API returned JSON that could not be read for " + action, e);
        }
    }
}
