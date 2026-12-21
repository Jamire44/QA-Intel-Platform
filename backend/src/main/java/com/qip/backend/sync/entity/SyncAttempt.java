package com.qip.backend.sync.entity;

import com.qip.backend.sync.enums.SourceIdentifier;
import com.qip.backend.sync.enums.SyncJobStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "sync_attempt")
public class SyncAttempt {

    // No-Arg Constructor
    protected SyncAttempt() {}

    public SyncAttempt(SyncJob syncJob, Long projectId, SourceIdentifier source, Instant startedAt, Instant prevCursor) {

        if (syncJob == null)
            throw new IllegalArgumentException("Parent Sync Job can not be null");

        if (projectId == null)
            throw new IllegalArgumentException("Project ID can not be null");

        if (source == null)
            throw new IllegalArgumentException("Source Identifier can not be null");

       if (startedAt == null)
           throw new IllegalArgumentException("Start At time can not be null");

       this.syncJob = syncJob;
       this.projectId = projectId;
       this.sourceIdentifier = source;
       this.startedAt = startedAt;
       this.status = SyncJobStatus.RUNNING;
       this.prevCursor = prevCursor;

    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sync_job_id", nullable = false)
    private SyncJob syncJob;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_identifier", nullable = false)
    private SourceIdentifier sourceIdentifier;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "prev_cursor")
    private Instant prevCursor;

    @Column(name = "new_cursor")
    private Instant newCursor;

    @Enumerated(EnumType.STRING)
    @Column(name = "attempt", nullable = false)
    private SyncJobStatus status;

    @Column(name = "error")
    private String error;

    public Long getId() {
        return id;
    }

    public SyncJob getSyncJob() {
        return syncJob;
    }

    public Long getProjectId() {
        return projectId;
    }

    public SourceIdentifier getSourceIdentifier() {
        return sourceIdentifier;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public Instant getPrevCursor() {
        return prevCursor;
    }

    public Instant getNewCursor() {
        return newCursor;
    }

    public SyncJobStatus getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }




    public void succeed(Instant syncFinished, Instant newCursor){
        if (this.status != SyncJobStatus.RUNNING)
            throw new IllegalStateException("This sync has already concluded");

        if (syncFinished == null)
            throw new IllegalArgumentException("Sync Finished should not be null");

        if (syncFinished.isBefore(this.startedAt))
            throw new IllegalStateException("Sync Finished can not be before this current time");

        if (newCursor  == null)
            throw new IllegalArgumentException("New Cursor should not be null");

        if (prevCursor != null && newCursor.isBefore(prevCursor))
            throw new IllegalStateException("New Cursor can not be before previous cursor");

        this.status = SyncJobStatus.SUCCESSFUL;
        this.finishedAt = syncFinished;
        this.newCursor = newCursor;
    }



    public void failed(Instant finishedAt, String reason){
        if (this.status != SyncJobStatus.RUNNING)
            throw new IllegalStateException("This sync has already concluded");

        if (reason == null || reason.isBlank())
            throw new IllegalArgumentException("Reason can not be null");

        if (finishedAt == null)
            throw new IllegalStateException("Finished Time can not be null");

        if (finishedAt.isBefore(this.startedAt))
            throw new IllegalStateException("Finished at can not be before started time");

        this.status = SyncJobStatus.FAILED;
        this.finishedAt = finishedAt;
        this.error = reason;
    }
}