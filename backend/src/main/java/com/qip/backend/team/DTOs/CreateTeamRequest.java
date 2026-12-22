package com.qip.backend.team.DTOs;

public record CreateTeamRequest(
        String jiraId,
        String name
) {}
