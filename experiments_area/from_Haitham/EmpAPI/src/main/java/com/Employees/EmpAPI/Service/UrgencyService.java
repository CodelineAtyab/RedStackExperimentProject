package com.Employees.EmpAPI.Service;

import org.springframework.stereotype.Service;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class UrgencyService {
    private static final Pattern URGENCY = Pattern.compile(
            "(?i)\\b(urgent|asap|immediately|action required|deadline today)\\b");

    public String findUrgentWord(String subject, String snippet) {
        Matcher matcher = URGENCY.matcher(subject + " " + snippet);
        return matcher.find() ? matcher.group() : null;
    }
}
