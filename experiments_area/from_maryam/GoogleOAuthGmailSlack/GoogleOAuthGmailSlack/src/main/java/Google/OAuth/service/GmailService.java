
package Google.OAuth.service;

import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class GmailService {

    private static final String GMAIL_BASE =
            "https://gmail.googleapis.com/gmail/v1/users/me";

    private static final Pattern URGENT_PATTERN = Pattern.compile(
            "(?i)\\b(urgent|asap|immediately|action required|deadline today)\\b"
    );

    private final JsonMapper jsonMapper;
    private final SlackService slackService;
    private final HttpClient client = HttpClient.newHttpClient();

    public GmailService(JsonMapper jsonMapper, SlackService slackService) {
        this.jsonMapper = jsonMapper;
        this.slackService = slackService;
    }

    public List<Map<String, Object>> getUrgentEmails(String accessToken) {

        try {
            String url = GMAIL_BASE +
                    "/messages?labelIds=INBOX&maxResults=10";

            JsonNode list = getRequest(url, accessToken);

            List<Map<String, Object>> emails = new ArrayList<>();

            for (JsonNode message : list.path("messages")) {

                String id = message.path("id").asText();

                String messageUrl = GMAIL_BASE + "/messages/" + id
                        + "?format=metadata"
                        + "&metadataHeaders=From"
                        + "&metadataHeaders=Subject";

                JsonNode email = getRequest(messageUrl, accessToken);

                String from = getHeader(email, "From");
                String subject = getHeader(email, "Subject");
                String snippet = email.path("snippet").asText();

                Matcher matcher = URGENT_PATTERN.matcher(
                        subject + " " + snippet
                );

                boolean urgent = matcher.find();
                String matched = urgent ? matcher.group() : null;

                Map<String, Object> result = new HashMap<>();

                result.put("from", from);
                result.put("subject", subject);
                result.put("snippet", snippet);
                result.put("urgent", urgent);
                result.put("matched", matched);

                emails.add(result);

                if (urgent) {
                    slackService.sendAlert(from, subject);
                }
            }

            return emails;

        } catch (Exception e) {
            throw new RuntimeException("Could not get Gmail messages", e);
        }
    }

    private JsonNode getRequest(String url, String accessToken)
            throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Gmail API error: " + response.statusCode()
            );
        }

        return jsonMapper.readTree(response.body());
    }

    private String getHeader(JsonNode email, String name) {

        for (JsonNode header :
                email.path("payload").path("headers")) {

            if (name.equalsIgnoreCase(header.path("name").asText())) {
                return header.path("value").asText();
            }
        }

        return "";
    }
}
