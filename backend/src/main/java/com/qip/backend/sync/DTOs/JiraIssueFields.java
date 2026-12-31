package com.qip.backend.sync.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraIssueFields(
        String summary,
        @JsonProperty("issuetype") JiraNamedValue jiraIssueType,
        JiraStatus status,
        List<JiraIdReference> fixVersions,
        @JsonProperty("project") JiraIdReference jiraProject,
        @JsonProperty("priority") JiraNamedValue jiraPriority,
        List<String> labels,
        String created,
        String updated,
        @JsonProperty("resolutiondate") String resolutionDate
){}
