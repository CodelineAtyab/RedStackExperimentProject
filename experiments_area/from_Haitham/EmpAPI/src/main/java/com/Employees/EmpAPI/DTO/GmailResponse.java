package com.Employees.EmpAPI.DTO;

public record GmailResponse(
        String from,
        String subject,
        boolean urgent,
        String matched
) {}