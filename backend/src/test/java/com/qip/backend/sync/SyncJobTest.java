package com.qip.backend.sync;

import com.qip.backend.sync.entity.SyncJob;
import com.qip.backend.sync.enums.SyncJobStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

public class SyncJobTest {

    private final Instant STARTED = Instant.parse("2026-12-19T16:20:00Z");
    private final Instant FINISHED = Instant.parse("2026-12-20T16:20:00Z");

    @Test
    void constructorCreationHappyPath(){

        SyncJob syncJob = new SyncJob(STARTED);

        assertNotNull(syncJob, "SyncJob instance should not be null");
    }

    @Test
    void constructorStartedAtIsNull(){
        assertThrows(IllegalArgumentException.class,
                () -> new SyncJob(null)
        );
    }

    @Test
    void completeSyncJobStatusSetToRunning(){

        SyncJob syncJob = new SyncJob(STARTED);

        assertThrows(IllegalArgumentException.class,
                () -> syncJob.complete(SyncJobStatus.RUNNING, FINISHED)
        );
    }

    @Test
    void completeStatusIsNotRunning(){

        SyncJob syncJob = new SyncJob(STARTED);

        syncJob.complete(SyncJobStatus.SUCCESSFUL, FINISHED);

        assertThrows(IllegalStateException.class,
                () -> syncJob.complete(SyncJobStatus.SUCCESSFUL, FINISHED)
        );
    }

    @Test
    void completeStatusIsSetToRunning(){

        SyncJob syncJob = new SyncJob(STARTED);

        assertThrows(IllegalArgumentException.class,
                () -> syncJob.complete(SyncJobStatus.RUNNING, FINISHED)
        );
    }

    @Test
    void completeFinishedAtBeforeStartedAt(){
        SyncJob syncJob = new SyncJob(FINISHED);

        assertThrows(IllegalStateException.class,
                () -> syncJob.complete(SyncJobStatus.SUCCESSFUL, STARTED)
        );
    }

    @Test
    void completeSyncJobStatusIsNull(){
        SyncJob syncJob = new SyncJob(STARTED);

        assertThrows(IllegalArgumentException.class,
                () -> syncJob.complete(null, FINISHED)
        );
    }

    @Test
    void completeFinishedAtIsNull(){
        SyncJob syncJob = new SyncJob(STARTED);

        assertThrows(IllegalArgumentException.class,
                () -> syncJob.complete(SyncJobStatus.SUCCESSFUL, null)
        );
    }
}
