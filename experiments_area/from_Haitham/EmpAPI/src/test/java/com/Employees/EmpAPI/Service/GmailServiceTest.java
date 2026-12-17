package com.Employees.EmpAPI.Service;

import com.Employees.EmpAPI.DTO.GmailResponse;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class GmailServiceTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final UrgencyService urgency = new UrgencyService();
    private final List<String> alerts = new CopyOnWriteArrayList<>();
    private HttpServer server;
    private GmailService gmail;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        String base = "http://127.0.0.1:" + server.getAddress().getPort();
        gmail = new GmailService(mapper, urgency, new SlackService(mapper, base + "/slack"), base + "/messages");
        server.createContext("/slack", request -> {
            if (!"POST".equals(request.getRequestMethod()) || request.getRequestHeaders().containsKey("Authorization")) {
                reply(request, 400, "invalid");
                return;
            }
            alerts.add(mapper.readTree(request.getRequestBody()).path("text").asString());
            reply(request, 200, "ok");
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private void reply(HttpExchange request, int status, String body) throws IOException {
        try (request) {
            byte[] bytes = body.getBytes(UTF_8);
            request.sendResponseHeaders(status, bytes.length);
            request.getResponseBody().write(bytes);
        }
    }

    @Test
    void matchesWholeWordsAndPreservesCase() {
        assertEquals("ASAP", urgency.findUrgentWord("", "Please reply ASAP"));
        assertEquals("URGENT", urgency.findUrgentWord("URGENT: invoice", ""));
        assertNull(urgency.findUrgentWord("", "This is not urgently needed"));
        assertNull(urgency.findUrgentWord("Lunch on Thursday?", ""));
        assertEquals("Action Required", urgency.findUrgentWord("Action Required", "immediately"));
        assertEquals("deadline today", urgency.findUrgentWord("", "deadline today!"));
        assertEquals("immediately", urgency.findUrgentWord("", "Reply immediately."));
    }

    @Test
    void sendsOneAlertPerUrgentMessageOnEachCall() {
        server.createContext("/messages", request -> {
            if (!"GET".equals(request.getRequestMethod()) ||
                    !"Bearer test".equals(request.getRequestHeaders().getFirst("Authorization"))) {
                reply(request, 401, "{}");
                return;
            }
            switch (request.getRequestURI().getPath()) {
                case "/messages" -> {
                    String query = request.getRequestURI().getQuery();
                    if (!query.contains("labelIds=INBOX") || !query.contains("maxResults=10")) {
                        reply(request, 400, "{}");
                        return;
                    }
                    reply(request, 200, """
                            {"messages":[{"id":"1"},{"id":"2"},{"id":"3"}]}
                            """);
                }
                case "/messages/1" -> reply(request, 200, """
                        {"snippet":"Please reply ASAP immediately","payload":{"headers":[
                        {"name":"subject","value":"Server down"},{"name":"From","value":"boss@example.com"}]}}
                        """);
                case "/messages/2" -> reply(request, 200, "{}");
                case "/messages/3" -> reply(request, 200, """
                        {"payload":{"headers":[{"name":"From","value":"hr@example.com"},
                        {"name":"Subject","value":"ACTION REQUIRED <!channel>"}]}}
                        """);
                default -> reply(request, 404, "{}");
            }
        });
        var expected = List.of(new GmailResponse("boss@example.com", "Server down", true, "ASAP"),
                new GmailResponse("", "", false, null),
                new GmailResponse("hr@example.com", "ACTION REQUIRED <!channel>", true, "ACTION REQUIRED"));
        for (int call = 1; call <= 2; call++) {
            assertEquals(expected, gmail.checkUrgentEmails("test"));
            assertEquals(2 * call, alerts.size());
        }
        assertEquals(":rotating_light: Urgent email from boss@example.com: Server down", alerts.get(0));
        assertEquals(":rotating_light: Urgent email from hr@example.com: ACTION REQUIRED &lt;!channel&gt;", alerts.get(1));
    }

    @Test
    void emptyInbox() {
        server.createContext("/messages", request -> reply(request, 200, "{}"));
        assertTrue(gmail.checkUrgentEmails("test").isEmpty());
        assertTrue(alerts.isEmpty());
    }

    @Test
    void failedDetailsAreNotReportedAsNormalEmails() {
        server.createContext("/messages", request -> reply(request, 403, "{}"));
        assertThrows(ResponseStatusException.class, () -> gmail.getMessageDetails("test", "1"));
        assertTrue(alerts.isEmpty());
    }

    @Test
    void missingWebhookIsReported() {
        var slack = new SlackService(mapper, "");
        var error = assertThrows(ResponseStatusException.class, () -> slack.sendAlert("sender", "URGENT"));
        assertEquals(503, error.getStatusCode().value());
    }
}
