package com.qip.backend.sync.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraIssue (
        @JsonProperty("id") String jiraId,
        @JsonProperty("key") String issueKey,
        JiraIssueFields fields
)
{}
