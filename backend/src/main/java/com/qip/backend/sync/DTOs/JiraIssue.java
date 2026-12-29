package com.qip.backend.sync.DTOs;

import java.time.LocalDate;

public record JiraIssue(
        Long id,
        String jiraId,
        String issueKey,
        String summary,
        String issueType,
        String status,
        String priority,
        LocalDate createdAt,
        LocalDate updatedAt,
        LocalDate closedAt
)
{}
