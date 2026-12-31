package com.qip.backend.sync.jira;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraReleaseDto(
        @JsonProperty("id") String jiraId,
        String name,
        @JsonProperty("releaseDate") LocalDate plannedReleaseDate,
        @JsonProperty("released") Boolean isReleased,
        @JsonProperty("projectId") String jiraProjectId
) {}
