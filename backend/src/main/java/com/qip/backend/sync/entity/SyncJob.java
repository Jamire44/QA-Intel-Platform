package com.qip.backend.sync.entity;

import com.qip.backend.sync.enums.SyncJobStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "sync_job")
public class SyncJob {

    // JPA No-aRG constructor
    protected SyncJob(){}

    public SyncJob(Instant startedAt){
        if (startedAt == null)
            throw new IllegalArgumentException("Started at time should not be null");

        this.startedAt = startedAt;
        this.status = SyncJobStatus.RUNNING;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "started_at")
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "status")
    private SyncJobStatus status;


    public Long getId() {
        return id;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public SyncJobStatus getStatus() {
        return status;
    }

    public void complete(SyncJobStatus syncJobStatus, Instant finishedAt){

        if (finishedAt == null) {
            throw new IllegalArgumentException("Finished time should not be null");
        }

        if (syncJobStatus == null) {
            throw new IllegalArgumentException("Sync Jobs Status should not be null");
        }

        if (finishedAt.isBefore(this.startedAt)) {
            throw new IllegalStateException("Finished at should not be before Started");
        }

        if (syncJobStatus == SyncJobStatus.RUNNING){
            throw new IllegalArgumentException("Not allowed to manually set the status to running");
        }

        if (this.status != SyncJobStatus.RUNNING){
            throw new IllegalArgumentException("Sync job already completed");
        }

        this.status = syncJobStatus;
        this.finishedAt = finishedAt;
    }
}
