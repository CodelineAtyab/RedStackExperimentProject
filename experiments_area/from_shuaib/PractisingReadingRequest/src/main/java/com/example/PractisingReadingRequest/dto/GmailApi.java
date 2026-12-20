package com.example.PractisingReadingRequest.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

// #930: only the parts of the Gmail API JSON that we read.
// Unknown fields are ignored.
public class GmailApi {

    // GET users/me/messages -> { "messages": [ { "id": "...", "threadId": "..." } ], ... }
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MessageList(List<MessageRef> messages) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MessageRef(String id) {}

    // GET users/me/messages/{id}?format=metadata
    // -> { "id": "...", "snippet": "...", "payload": { "headers": [ { "name": "From", "value": "..." } ] } }
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Message(String id, String snippet, Payload payload) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Payload(List<Header> headers) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Header(String name, String value) {}
}
