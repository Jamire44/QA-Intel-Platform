package com.qip.backend.sync.service;

import com.qip.backend.sync.DTOs.SyncAttemptDto;
import com.qip.backend.sync.entity.SyncAttempt;
import com.qip.backend.sync.entity.SyncJob;
import com.qip.backend.sync.enums.SourceIdentifier;
import com.qip.backend.sync.enums.SyncJobStatus;
import com.qip.backend.sync.repository.SyncAttemptRepository;
import com.qip.backend.sync.repository.SyncJobRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class SyncAttemptService {

    private final SyncAttemptRepository syncAttemptRepository;
    private final SyncJobRepository syncJobRepository;

    public SyncAttemptService(SyncAttemptRepository syncAttemptRepository, SyncJobRepository syncJobRepository) {
        this.syncAttemptRepository = syncAttemptRepository;
        this.syncJobRepository = syncJobRepository;
    }

    public List<SyncAttemptDto> getAllSyncAttempts(){

        List<SyncAttempt> syncAttempts = syncAttemptRepository.findAll();

        return syncAttempts.stream()
                .map(this::toSyncAttemptDto)
                .toList();
    }

    public Instant getLastSuccessfulCursor(Long projectId, SourceIdentifier source){
        Optional<SyncAttempt> syncAttempt = syncAttemptRepository.findFirstByProjectIdAndSourceIdentifierAndStatusOrderByFinishedAtDesc(projectId, source, SyncJobStatus.SUCCESSFUL);
        return syncAttempt.map(SyncAttempt::getNewCursor)
                .orElse(null);
    }

    @Transactional
    public SyncAttemptDto startSyncAttempt(Long syncJobId, Long projectId, SourceIdentifier source){

        SyncJob syncJob = syncJobRepository.findById(syncJobId)
                .orElseThrow(() -> new NoSuchElementException("Could not find sync job using this ID"));

        if (syncJob.getStatus() != SyncJobStatus.RUNNING)
            throw new IllegalStateException("Sync Attempt can not continue when Sync Job is finished");

        Instant lastSuccessfulCursor = this.getLastSuccessfulCursor(projectId, source);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, projectId, source, Instant.now(), lastSuccessfulCursor);

        SyncAttempt savedSyncAttempt = syncAttemptRepository.save(syncAttempt);

        return toSyncAttemptDto(savedSyncAttempt);
    }


    @Transactional
    public SyncAttemptDto succeedSyncAttempt(Long syncAttemptId, Instant newCursor){
        SyncAttempt syncAttempt = syncAttemptRepository.findById(syncAttemptId)
                .orElseThrow(() -> new NoSuchElementException("Could not find Sync Attempt using this ID"));

        if (syncAttempt.getStatus() != SyncJobStatus.RUNNING)
            throw new IllegalStateException("Sync Attempt has already concluded");

        syncAttempt.succeed(Instant.now(), newCursor);

        return toSyncAttemptDto(syncAttempt);
    }

    @Transactional
    public SyncAttemptDto failedSyncAttempt(Long syncAttemptId, String error){

        SyncAttempt syncAttempt = syncAttemptRepository.findById(syncAttemptId)
                .orElseThrow(() -> new NoSuchElementException("Could not find Sync Attempt using this ID"));

        if (syncAttempt.getStatus() != SyncJobStatus.RUNNING)
            throw new IllegalStateException("Sync Attempt has already concluded");

        syncAttempt.failed(Instant.now(), error);

        return toSyncAttemptDto(syncAttempt);
    }


    private SyncAttemptDto toSyncAttemptDto(SyncAttempt syncAttempt){
        return new SyncAttemptDto(
                syncAttempt.getId(),
                syncAttempt.getSyncJob().getId(),
                syncAttempt.getProjectId(),
                syncAttempt.getSourceIdentifier(),
                syncAttempt.getStartedAt(),
                syncAttempt.getFinishedAt(),
                syncAttempt.getPrevCursor(),
                syncAttempt.getNewCursor(),
                syncAttempt.getStatus(),
                syncAttempt.getError()
        );
    }

}
