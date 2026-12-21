package com.example.PractisingReadingRequest.service;

import com.example.PractisingReadingRequest.dto.GmailApi;
import com.example.PractisingReadingRequest.exception.GmailApiException;
import kong.unirest.core.HttpResponse;
import kong.unirest.core.Unirest;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

// #930: READ-ONLY access to Gmail. Only GET requests, never send/delete/modify.
// The access token is the user's Google token (scope gmail.readonly),
// sent to the resource server (Gmail API) as "Authorization: Bearer <token>".
@Service
public class GmailService {

    private static final String GMAIL_BASE = "https://gmail.googleapis.com/gmail/v1/users/me";
    private static final int MAX_MESSAGES = 10;

    private final JsonMapper jsonMapper;

    public GmailService(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    // The 10 most recent INBOX messages (Gmail returns newest first)
    public List<GmailApi.Message> latestInboxMessages(String accessToken) {
        HttpResponse<String> listResponse = Unirest.get(GMAIL_BASE + "/messages")
                .header("Authorization", "Bearer " + accessToken)
                .queryString("labelIds", "INBOX")
                .queryString("maxResults", MAX_MESSAGES)
                .asString();
        checkOk(listResponse, "list messages");

        GmailApi.MessageList list = jsonMapper.readValue(listResponse.getBody(), GmailApi.MessageList.class);
        List<GmailApi.Message> messages = new ArrayList<>();
        if (list.messages() == null) {
            return messages; // empty inbox
        }

        for (GmailApi.MessageRef ref : list.messages()) {
            messages.add(getMessage(accessToken, ref.id()));
        }
        return messages;
    }

    // One message, only the From and Subject headers + the snippet
    private GmailApi.Message getMessage(String accessToken, String id) {
        HttpResponse<String> response = Unirest.get(GMAIL_BASE + "/messages/{id}")
                .routeParam("id", id)
                .header("Authorization", "Bearer " + accessToken)
                .queryString("format", "metadata")
                .queryString("metadataHeaders", List.of("From", "Subject"))
                .asString();
        checkOk(response, "read message " + id);
        return jsonMapper.readValue(response.getBody(), GmailApi.Message.class);
    }

    public static String header(GmailApi.Message message, String name) {
        if (message.payload() == null || message.payload().headers() == null) {
            return "";
        }
        for (GmailApi.Header h : message.payload().headers()) {
            if (name.equalsIgnoreCase(h.name())) {
                return h.value();
            }
        }
        return "";
    }

    private void checkOk(HttpResponse<String> response, String action) {
        if (response.getStatus() == 200) {
            return;
        }
        String hint = "";
        if (response.getStatus() == 403) {
            hint = " (the token probably has no gmail.readonly scope yet: sign out at /logout and sign in again)";
        } else if (response.getStatus() == 401) {
            hint = " (the access token expired or is invalid: sign out at /logout and sign in again)";
        }
        throw new GmailApiException(response.getStatus(),
                "Gmail API could not " + action + ": HTTP " + response.getStatus() + hint);
    }
}
