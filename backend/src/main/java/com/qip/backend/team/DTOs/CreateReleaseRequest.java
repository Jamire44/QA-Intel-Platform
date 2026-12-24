package com.qip.backend.team.DTOs;

import com.qip.backend.team.entity.Project;

import java.time.LocalDate;

public record CreateReleaseRequest(
        String jiraId,
        String name,
        LocalDate plannedReleaseDate,
        boolean isReleased,
        Long projectId
) {}
