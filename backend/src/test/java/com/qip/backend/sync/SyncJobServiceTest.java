package com.qip.backend.sync;

import com.qip.backend.sync.DTOs.SyncJobDto;
import com.qip.backend.sync.entity.SyncJob;
import com.qip.backend.sync.enums.SyncJobStatus;
import com.qip.backend.sync.repository.SyncJobRepository;
import com.qip.backend.sync.service.SyncJobService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SyncJobServiceTest {

    private final Instant STARTEDONE = Instant.parse("2026-12-19T16:20:00Z");
    private final Instant STARTEDTWO = Instant.parse("2026-12-20T16:20:00Z");

    @Test
    void findAllSyncJobEmptyRepository(){
        SyncJobRepository repository = mock(SyncJobRepository.class);
        SyncJobService syncJobService = new SyncJobService(repository);

        when(repository.findAll()).thenReturn(List.of());

        List<SyncJobDto> syncJobs = syncJobService.findAllSyncJobs();

        assertTrue(syncJobs.isEmpty());
        verify(repository).findAll();
    }

    @Test
    void findAllSyncJobsHappy(){

        SyncJobRepository repository = mock(SyncJobRepository.class);
        SyncJobService syncJobService = new SyncJobService(repository);
        SyncJob syncJob = new SyncJob(STARTEDONE);
        SyncJob syncJob2 = new SyncJob(STARTEDTWO);

        when(repository.findAll()).thenReturn(List.of(syncJob, syncJob2));

        List<SyncJobDto> res = syncJobService.findAllSyncJobs();

        assertEquals(res.size(), 2);

        assertEquals(STARTEDONE, res.get(0).startedAt());
        assertEquals(STARTEDTWO, res.get(1).startedAt());

        assertEquals(SyncJobStatus.RUNNING, res.get(0).status());
        assertEquals(SyncJobStatus.RUNNING, res.get(1).status());

        assertEquals(null, res.get(0).finishedAt());
        assertEquals(null, res.get(1).finishedAt());

    }

    @Test
    void startSyncJobHappy(){

        SyncJobRepository repository = mock(SyncJobRepository.class);
        SyncJobService syncJobService = new SyncJobService(repository);

        when(repository.save(any(SyncJob.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        SyncJobDto result = syncJobService.startSyncJob();

        assertNotNull(result.startedAt());
        assertNull(result.finishedAt());
        assertEquals(SyncJobStatus.RUNNING, result.status());
    }

    @Test
    void completeSyncJobHappy(){

        SyncJobRepository repository = mock(SyncJobRepository.class);
        SyncJobService syncJobService = new SyncJobService(repository);

        SyncJob job = new SyncJob(Instant.EPOCH);

        when(repository.findById(1L))
                .thenReturn(Optional.of(job));

        SyncJobDto res = syncJobService.completeSyncJob(1L, SyncJobStatus.SUCCESSFUL);

        assertEquals(SyncJobStatus.SUCCESSFUL, res.status());
        assertNotNull(res.finishedAt());
        assertEquals(Instant.EPOCH, res.startedAt());

        verify(repository).findById(1L);
    }

}
