package com.example.empapi.service;

import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class UrgencyService {
    private static final Pattern URGENT_PATTERN =
            Pattern.compile("(?i)\\b(urgent|asap|immediately|action required|deadline today)\\b");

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

    public String findUrgentWord(String subject, String snippet) {
        String matched = findUrgentWord(subject);
        if (matched != null) {
            return matched;
        }
        return findUrgentWord(snippet);
    }
}
