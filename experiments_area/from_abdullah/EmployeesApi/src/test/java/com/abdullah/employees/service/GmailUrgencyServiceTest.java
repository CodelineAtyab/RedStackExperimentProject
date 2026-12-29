package com.abdullah.employees.service;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.*;

class GmailUrgencyServiceTest {

    @Test
    void urgencyMatchesWholeWordsIgnoringCase() {
        assertEquals("ASAP", GmailUrgencyService.classify("", "", "Please reply ASAP").matched());
        assertEquals("URGENT", GmailUrgencyService.classify("", "URGENT: invoice", "").matched());
        assertFalse(GmailUrgencyService.classify("", "", "This is not urgently needed").urgent());
        assertFalse(GmailUrgencyService.classify("", "Lunch on Thursday?", "").urgent());
        assertEquals("ACTION REQUIRED", GmailUrgencyService.classify("", "ACTION", "REQUIRED").matched());
    }

    @Test
    void readsInboxAndPostsOnlyUrgentEmailsToSlack() throws IOException {
        var json = JsonMapper.builder().build();
        var messages = new CopyOnWriteArrayList<String>();
        var gmailRequests = new CopyOnWriteArrayList<String>();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/gmail", exchange -> {
            var uri = exchange.getRequestURI();
            gmailRequests.add(exchange.getRequestMethod() + " " + uri + " "
                    + exchange.getRequestHeaders().getFirst("Authorization"));
            String body = switch (uri.getPath()) {
                case "/gmail" -> "{\"messages\":[{\"id\":\"one\"},{\"id\":\"two\"},{\"id\":\"three\"}]}";
                case "/gmail/one" -> email("boss@example.test", "Server down", "Please fix this ASAP");
                case "/gmail/two" -> email("news@example.test", "Weekly digest", "News");
                case "/gmail/three" -> email("hr@example.test", "ACTION REQUIRED: contract", "Review");
                default -> "{}";
            };
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            try (var out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.createContext("/slack", exchange -> {
            if (!"POST".equals(exchange.getRequestMethod())
                    || exchange.getRequestHeaders().getFirst("Authorization") != null) {
                exchange.sendResponseHeaders(400, -1);
                exchange.close();
                return;
            }
            var payload = json.readTree(exchange.getRequestBody().readAllBytes());
            messages.add(payload.path("text").asText());
            exchange.sendResponseHeaders(200, 2);
            try (var out = exchange.getResponseBody()) {
                out.write("ok".getBytes(StandardCharsets.UTF_8));
            }
        });
        server.start();
        String base = "http://127.0.0.1:" + server.getAddress().getPort();
        var service = new GmailUrgencyService(json, base + "/gmail", base + "/slack");
        try {
            var checked = service.checkInbox("fixture");
            assertEquals(3, checked.size());
            assertEquals("ASAP", checked.get(0).matched());
            assertNull(checked.get(1).matched());
            assertEquals("ACTION REQUIRED", checked.get(2).matched());
            assertEquals(List.of(
                    ":rotating_light: Urgent email from boss@example.test: Server down",
                    ":rotating_light: Urgent email from hr@example.test: ACTION REQUIRED: contract"), messages);
            assertEquals(4, gmailRequests.size());
            assertTrue(gmailRequests.get(0).contains("labelIds=INBOX"));
            assertTrue(gmailRequests.get(0).contains("maxResults=10"));
            assertTrue(gmailRequests.stream().allMatch(request ->
                    request.startsWith("GET ") && request.endsWith("Bearer fixture")));
        } finally {
            service.close();
            server.stop(0);
        }
    }

    private static String email(String from, String subject, String snippet) {
        return """
                {"snippet":"%s","payload":{"headers":[
                {"name":"From","value":"%s"},{"name":"Subject","value":"%s"}]}}
                """.formatted(snippet, from, subject);
    }
}
