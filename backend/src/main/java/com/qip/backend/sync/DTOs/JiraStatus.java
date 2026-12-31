package com.qip.backend.sync.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraStatus(
        String name,
        JiraStatusCategory statusCategory
) {}
