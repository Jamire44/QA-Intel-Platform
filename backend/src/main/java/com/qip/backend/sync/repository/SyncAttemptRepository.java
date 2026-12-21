package com.qip.backend.sync.repository;

import com.qip.backend.sync.entity.SyncAttempt;
import com.qip.backend.sync.enums.SourceIdentifier;
import com.qip.backend.sync.enums.SyncJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface SyncAttemptRepository extends JpaRepository<SyncAttempt, Long> {

    Optional<SyncAttempt> findFirstByProjectIdAndSourceIdentifierAndStatusOrderByFinishedAtDesc(Long projectId, SourceIdentifier source, SyncJobStatus status);

}
