package com.qip.backend.team.DTOs;

public record CreateProjectRequest(
        Long teamId,
        String jiraId,
        String name
){}
