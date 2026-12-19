package com.qip.backend.sync.service;

import com.qip.backend.sync.DTOs.SyncJobDto;
import com.qip.backend.sync.entity.SyncJob;
import com.qip.backend.sync.repository.SyncJobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SyncJobService {

    private final SyncJobRepository syncJobRepository;

    public SyncJobService(SyncJobRepository syncJobRepository) {
        this.syncJobRepository = syncJobRepository;
    }

    public List<SyncJobDto> findAllSyncJobs(){

        List<SyncJob> syncJobs = syncJobRepository.findAll();

        return syncJobs.stream()
                .map(syncJob -> new SyncJobDto(
                        syncJob.getId(),
                        syncJob.getStartedAt(),
                        syncJob.getFinishedAt(),
                        syncJob.getStatus()
                ))
                .toList();
    }
}
