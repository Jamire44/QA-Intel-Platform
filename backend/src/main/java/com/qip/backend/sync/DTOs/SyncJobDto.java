package com.qip.backend.sync.DTOs;

import java.time.Instant;

public record SyncJobDto(
        Long id,
        Instant startedAt,
        Instant finishedAt,
        String status
)
{}
