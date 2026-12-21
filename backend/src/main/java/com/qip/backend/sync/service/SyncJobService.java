package com.qip.backend.sync.service;

import com.qip.backend.sync.DTOs.SyncJobDto;
import com.qip.backend.sync.entity.SyncJob;
import com.qip.backend.sync.enums.SyncJobStatus;
import com.qip.backend.sync.repository.SyncJobRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class SyncJobService {

    private final SyncJobRepository syncJobRepository;

    public SyncJobService(SyncJobRepository syncJobRepository) {
        this.syncJobRepository = syncJobRepository;
    }

    public SyncJobDto findSyncJobById(Long id){
        Optional<SyncJob> syncJob = syncJobRepository.findById(id);
        return syncJob.map(this::toSyncJobDto)
                .orElseThrow(() -> new NoSuchElementException("Sync job not found"));
    }

    public List<SyncJobDto> findAllSyncJobs(){

        List<SyncJob> syncJobs = syncJobRepository.findAll();

        return syncJobs.stream()
                .map(this::toSyncJobDto)
                .toList();
    }

    public SyncJobDto startSyncJob(){

        Instant current = Instant.now();

        SyncJob syncJob = new SyncJob(current);

        SyncJob savedSyncJob = syncJobRepository.save(syncJob);

        return toSyncJobDto(savedSyncJob);
    }

    @Transactional
    public SyncJobDto completeSyncJob(Long syncId, SyncJobStatus status){

        SyncJob syncJob = syncJobRepository.findById(syncId)
                .orElseThrow(() -> new IllegalArgumentException("Sync Job Not Found"));

        syncJob.complete(status, Instant.now());

        return toSyncJobDto(syncJob);
    }



    SyncJobDto toSyncJobDto(SyncJob syncJob){
        return new SyncJobDto(
                syncJob.getId(),
                syncJob.getStartedAt(),
                syncJob.getFinishedAt(),
                syncJob.getStatus()
        );
    }
}
