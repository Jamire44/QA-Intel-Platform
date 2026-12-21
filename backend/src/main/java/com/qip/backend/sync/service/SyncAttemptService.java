package com.qip.backend.sync.service;

import com.qip.backend.sync.DTOs.SyncAttemptDto;
import com.qip.backend.sync.entity.SyncAttempt;
import com.qip.backend.sync.enums.SourceIdentifier;
import com.qip.backend.sync.enums.SyncJobStatus;
import com.qip.backend.sync.repository.SyncAttemptRepository;
import org.hibernate.boot.jaxb.SourceType;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class SyncAttemptService {

    private final SyncAttemptRepository syncAttemptRepository;

    public SyncAttemptService(SyncAttemptRepository syncAttemptRepository) {
        this.syncAttemptRepository = syncAttemptRepository;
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
