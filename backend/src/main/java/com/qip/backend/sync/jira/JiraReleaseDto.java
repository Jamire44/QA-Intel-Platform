package com.qip.backend.sync.jira;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraReleaseDto(
        String jiraId,
        String name,
        LocalDate plannedReleaseDate,
        Boolean isReleased,
        String jiraProjectId
) {}
