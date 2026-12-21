package com.qip.backend.sync;

import com.qip.backend.sync.entity.SyncAttempt;
import com.qip.backend.sync.entity.SyncJob;
import com.qip.backend.sync.enums.SourceIdentifier;
import com.qip.backend.sync.enums.SyncJobStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

public class SyncAttemptTest {

    private final Instant PREV_CURSOR = Instant.parse("2026-12-16T16:20:00Z");
    private final Instant NEW_CURSOR = Instant.parse("2026-12-20T16:19:00Z");
    private final Instant STARTED = Instant.parse("2026-12-19T16:20:00Z");
    private final Instant FINISHED = Instant.parse("2026-12-20T16:20:00Z");

    @Test
    void successCorrectlyUpdatesEntity(){

        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);

        syncAttempt.succeed(FINISHED, NEW_CURSOR);

        assertEquals(SyncJobStatus.SUCCESSFUL, syncAttempt.getStatus());
        assertEquals(FINISHED, syncAttempt.getFinishedAt());
        assertEquals(NEW_CURSOR, syncAttempt.getNewCursor());
    }

    @Test
    void successFailWhenStatusIsFinished(){

        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);

        syncAttempt.succeed(FINISHED, NEW_CURSOR);

        assertThrows(IllegalStateException.class,
                () -> syncAttempt.succeed(FINISHED, NEW_CURSOR)
        );
    }

    @Test
    void successFailsWhenSyncFinishedIsNull(){
        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);

        assertThrows(IllegalArgumentException.class,
                () -> syncAttempt.succeed(null, NEW_CURSOR)
        );
    }

    @Test
    void successFailsWhenSyncFinishedIsBeforeTheStartTime(){

        Instant BEFORE_STARTED = Instant.parse("2026-12-18T16:20:00Z");
        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);

        assertThrows(IllegalStateException.class,
                () -> syncAttempt.succeed(BEFORE_STARTED, NEW_CURSOR)
        );
    }

    @Test
    void successFailsWhenNewCursorFinishedIsBeforeThePrevCursor(){

        Instant BEFORE_PREV_CURSOR = Instant.parse("2026-12-16T16:15:00Z");
        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);

        assertThrows(IllegalStateException.class,
                () -> syncAttempt.succeed(FINISHED, BEFORE_PREV_CURSOR)
        );
    }

    @Test
    void failedHappyPath(){

        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);
        Instant prev_cursor = syncAttempt.getPrevCursor();

        syncAttempt.failed(FINISHED, "testing");

        assertEquals(SyncJobStatus.FAILED, syncAttempt.getStatus());
        assertEquals(FINISHED, syncAttempt.getFinishedAt());
        assertEquals("testing", syncAttempt.getError());
        assertEquals(prev_cursor, syncAttempt.getPrevCursor());
        assertNull(syncAttempt.getNewCursor());
    }

    @Test
    void failedFailsWhenStatusIsFinished(){
        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);

        syncAttempt.succeed(FINISHED, NEW_CURSOR);

        assertThrows(IllegalStateException.class,
                () -> syncAttempt.failed(FINISHED, "failed")
        );
    }

    @Test
    void failFailsWhenReasonIsNull(){

        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);

        assertThrows(IllegalArgumentException.class,
                () -> syncAttempt.failed(FINISHED, null)
        );
    }

    @Test
    void failFailsWhenReasonIsBlank(){
        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);

        assertThrows(IllegalArgumentException.class,
                () -> syncAttempt.failed(FINISHED, "")
        );
    }

    @Test
    void failsWhenNullNewCursor(){
        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);

        assertThrows(IllegalArgumentException.class,
                () -> syncAttempt.succeed(FINISHED, null)
        );
    }

    @Test
    void constructorAllowsNullPreviousCursor(){
        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, null);

        assertEquals(null, syncAttempt.getPrevCursor());
    }

    @Test
    void constructorCreationValidation(){
        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);

        assertEquals(syncJob, syncAttempt.getSyncJob());
        assertEquals(1L, syncAttempt.getProjectId());
        assertEquals(SourceIdentifier.JIRA, syncAttempt.getSourceIdentifier());
        assertEquals(STARTED, syncAttempt.getStartedAt());
        assertEquals(PREV_CURSOR, syncAttempt.getPrevCursor());
        assertEquals(SyncJobStatus.RUNNING, syncAttempt.getStatus());
        assertNull(syncAttempt.getFinishedAt());
        assertNull(syncAttempt.getNewCursor());
        assertNull(syncAttempt.getError());
    }

    @Test
    void failedFailsWhenFinishTimeIsInvalid(){

        Instant BEFORE_STARTED = Instant.parse("2026-12-18T16:20:00Z");
        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);

        assertThrows(IllegalStateException.class,
                () -> syncAttempt.failed(BEFORE_STARTED, "testing")
        );
    }

    @Test
    void succeedAlreadyConcluded(){
        SyncJob syncJob = new SyncJob(STARTED);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, 1L, SourceIdentifier.JIRA, STARTED, PREV_CURSOR);
        syncAttempt.succeed(FINISHED, NEW_CURSOR);

        assertThrows(IllegalStateException.class,
                () -> syncAttempt.succeed(FINISHED, NEW_CURSOR)
        );
    }

}
