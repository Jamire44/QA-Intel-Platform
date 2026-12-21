package com.qip.backend.sync.DTOs;

import com.qip.backend.sync.entity.SyncJob;
import com.qip.backend.sync.enums.SourceIdentifier;
import com.qip.backend.sync.enums.SyncJobStatus;
import jakarta.persistence.*;

import java.time.Instant;

public record SyncAttemptDto(
        Long id,
        Long syncJobId,
        Long projectId,
        SourceIdentifier sourceIdentifier,
        Instant startedAt,
        Instant finishedAt,
        Instant prevCursor,
        Instant newCursor,
        SyncJobStatus status,
        String error
)
{}
