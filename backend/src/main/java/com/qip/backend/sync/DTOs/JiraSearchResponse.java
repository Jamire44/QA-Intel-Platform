package com.qip.backend.sync.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraSearchResponse(
        @JsonProperty("issues") List<JiraIssue> jiraIssues,
        @JsonProperty("nextPageToken") String nextPageToken,
        @JsonProperty("isLast") Boolean isLast
) {}
