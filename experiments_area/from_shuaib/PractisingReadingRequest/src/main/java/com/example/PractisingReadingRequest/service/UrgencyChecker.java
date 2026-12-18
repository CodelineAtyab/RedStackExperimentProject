package com.example.PractisingReadingRequest.service;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// #930: decides if an email looks urgent, using a regex only.
@Component
public class UrgencyChecker {

    // (?i) = case-insensitive, \b = word boundary (whole words only,
    // so "urgently" does NOT match "urgent").
    public static final String URGENT_REGEX =
            "(?i)\\b(urgent|asap|immediately|action required|deadline today)\\b";

    private static final Pattern URGENT_PATTERN = Pattern.compile(URGENT_REGEX);

    // Returns the matched text exactly as written in the email (e.g. "ASAP"), or null if not urgent.
    public String findUrgentWord(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        Matcher matcher = URGENT_PATTERN.matcher(text);
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }
}
