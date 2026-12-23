package com.Employees.EmpAPI.Service;

import com.Employees.EmpAPI.DTO.GmailResponse;
import kong.unirest.core.Unirest;
import kong.unirest.core.HttpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;


@Service
public class GmailService {
    private static final String GMAIL_URL = "https://gmail.googleapis.com/gmail/v1/users/me/messages";
    private final ObjectMapper objectMapper;
    private final UrgencyService urgencyService;
    private final SlackService slackService;
    private final String messagesUrl;

    @Autowired
    public GmailService(ObjectMapper objectMapper, UrgencyService urgencyService, SlackService slackService) {
        this(objectMapper, urgencyService, slackService, GMAIL_URL);
    }

    GmailService(ObjectMapper objectMapper, UrgencyService urgencyService, SlackService slackService, String messagesUrl) {
        this.objectMapper = objectMapper;
        this.urgencyService = urgencyService;
        this.slackService = slackService;
        this.messagesUrl = messagesUrl;
    }

    public List<String> getRecentMessages(String accessToken) {
        HttpResponse<String> response = Unirest.get(messagesUrl)
                .header("Authorization", "Bearer " + accessToken)
                .queryString("labelIds", "INBOX")
                .queryString("maxResults", 10)
                .asString();
        JsonNode root = readResponse(response);
        JsonNode messages = root.path("messages");
        List<String> messageIds = new ArrayList<>();
        for (JsonNode message : messages) {
            String id = message.path("id").asString();
            messageIds.add(id);
        }
        return messageIds;
    }

    public JsonNode getMessageDetails(String accessToken, String messageId) {
        String url = messagesUrl + "/" + messageId;
        HttpResponse<String> response = Unirest.get(url)
                .header("Authorization", "Bearer " + accessToken)
                .queryString("fields", "id,snippet,payload(headers)")
                .asString();
        return readResponse(response);
    }

    private JsonNode readResponse(HttpResponse<String> response) {
        if (response.getStatus() != 200) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Gmail returned " + response.getStatus());
        }
        return objectMapper.readTree(response.getBody());
    }

    public List<GmailResponse> checkUrgentEmails(String accessToken) {
        List<String> ids = getRecentMessages(accessToken);
        List<GmailResponse> results = new ArrayList<>();
        for (String id : ids) {

            JsonNode message = getMessageDetails(accessToken, id);


            String snippet = message.path("snippet").asString("");
            JsonNode headers = message.path("payload").path("headers");

            String from = "";
            String subject = "";

            for (JsonNode header : headers) {
                String name = header.path("name").asString("");
                String value = header.path("value").asString("");

                if ("From".equalsIgnoreCase(name)) {
                    from = value;
                }

                if ("Subject".equalsIgnoreCase(name)) {
                    subject = value;
                }
            }


            String matched = urgencyService.findUrgentWord(subject, snippet);
            boolean urgent = matched != null;
            if (urgent) {
                slackService.sendAlert(from, subject);
            }
            results.add(new GmailResponse(from, subject, urgent, matched));
        }

        return results;

    }
}
