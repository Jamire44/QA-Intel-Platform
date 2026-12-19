package com.qip.backend.sync.DTOs;

import com.qip.backend.sync.enums.SyncJobStatus;

import java.time.Instant;

public record SyncJobDto(
        Long id,
        Instant startedAt,
        Instant finishedAt,
        SyncJobStatus status
)
{}
