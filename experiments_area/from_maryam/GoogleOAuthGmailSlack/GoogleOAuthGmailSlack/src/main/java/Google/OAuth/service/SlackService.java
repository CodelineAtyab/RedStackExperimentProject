
package Google.OAuth.service;

import kong.unirest.core.Unirest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

@Service
public class SlackService {

    @Value("${slack.webhook-url}")
    private String webhookUrl;

    private final JsonMapper jsonMapper;

    public SlackService(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public void sendAlert(String from, String subject) {

        try {
            String message = "Urgent email from " + from + ": " + subject;

            String body = jsonMapper.writeValueAsString(
                    Map.of("text", message));

            var response = Unirest.post(webhookUrl)
                    .header("Content-Type", "application/json").body(body)
                    .asString();

            if (response.getStatus() != 200) {
                throw new RuntimeException("Slack alert failed");
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Could not send Slack alert", e );
        }
    }
}
