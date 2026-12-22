package com.qip.backend.team.DTOs;

public record ProjectDto (
        Long id,
        Long teamId,
        String jiraId,
        String name
)
{}