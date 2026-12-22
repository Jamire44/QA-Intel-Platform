package com.qip.backend.sync;

import com.qip.backend.sync.DTOs.SyncAttemptDto;
import com.qip.backend.sync.entity.SyncAttempt;
import com.qip.backend.sync.entity.SyncJob;
import com.qip.backend.sync.enums.SourceIdentifier;
import com.qip.backend.sync.enums.SyncJobStatus;
import com.qip.backend.sync.repository.SyncAttemptRepository;
import com.qip.backend.sync.repository.SyncJobRepository;
import com.qip.backend.sync.service.SyncAttemptService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(properties = "spring.datasource.url=jdbc:postgresql://localhost:5434/qip_test")
@Transactional
public class SyncAttemptServiceTest {


    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    SyncJobRepository syncJobRepository;

    @Autowired
    SyncAttemptService syncAttemptService;

    @Autowired
    SyncAttemptRepository syncAttemptRepository;

    @Autowired
    EntityManager entityManager;


    @Test
    void findLatestSuccessfullAttemptWhenNoneExists(){
        Optional<SyncAttempt> nullFirst = syncAttemptRepository.findFirstByProjectIdAndSourceIdentifierAndStatusOrderByFinishedAtDesc(1L, SourceIdentifier.JIRA, SyncJobStatus.SUCCESSFUL);
        assertEquals(Optional.empty(), nullFirst);
    }

    @Test
    void getLastSuccessfulCursorReturnsSuccessfulCursor(){

        Instant newCursor = Instant.parse("2026-12-20T12:01:00Z");
        Instant prevCursor = Instant.parse("2026-12-19T12:00:00Z");
        Instant startedAt = Instant.parse("2026-12-20T12:00:00Z");
        Instant syncFinishedAt = Instant.parse("2026-12-21T12:00:00Z");

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1234",
                "Payments API"
        );

        SyncJob syncJob = new SyncJob(startedAt);
        SyncJob savedSyncJob = syncJobRepository.save(syncJob);


        SyncAttempt syncAttempt = new SyncAttempt(savedSyncJob, projectId, SourceIdentifier.JIRA, startedAt, prevCursor);
        syncAttempt.succeed(syncFinishedAt, newCursor);
        SyncAttempt syncAttempt1 = syncAttemptRepository.saveAndFlush(syncAttempt);

        Instant result = syncAttemptService.getLastSuccessfulCursor(projectId, SourceIdentifier.JIRA);

        assertEquals(syncAttempt1.getNewCursor(), result);

    }

    @Test
    void getLastSuccessfulCursorReturnsSuccessfulCursorWhenMoreThanOneSuccessfulSyncAttempt(){

        Instant newCursorOne = Instant.parse("2026-12-20T12:01:00Z");
        Instant prevCursorOne = Instant.parse("2026-12-19T12:00:00Z");
        Instant startedAtOne = Instant.parse("2026-12-20T12:00:00Z");
        Instant syncFinishedAtOne = Instant.parse("2026-12-21T12:00:00Z");

        Instant newCursorTwo = Instant.parse("2026-12-21T12:01:00Z");
        Instant prevCursorTwo = Instant.parse("2026-12-21T12:00:00Z");
        Instant startedAtTwo = Instant.parse("2026-12-21T12:00:00Z");
        Instant syncFinishedAtTwo = Instant.parse("2026-12-22T12:00:00Z");

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1234",
                "Payments"
        );

        SyncJob syncJob = new SyncJob(startedAtOne);
        SyncJob savedSyncJob = syncJobRepository.save(syncJob);

        SyncAttempt syncAttemptOne = new SyncAttempt(savedSyncJob, projectId, SourceIdentifier.JIRA, startedAtOne, prevCursorOne);
        syncAttemptOne.succeed(syncFinishedAtOne, newCursorOne);
        syncAttemptRepository.saveAndFlush(syncAttemptOne);

        SyncAttempt syncAttemptTwo = new SyncAttempt(savedSyncJob, projectId, SourceIdentifier.JIRA, startedAtTwo, prevCursorTwo);
        syncAttemptTwo.succeed(syncFinishedAtTwo, newCursorTwo);
        syncAttemptRepository.saveAndFlush(syncAttemptTwo);

        Instant result = syncAttemptService.getLastSuccessfulCursor(projectId, SourceIdentifier.JIRA);

        assertEquals(newCursorTwo, result);
    }

    @Test
    void getLastSuccessfulCursorReturnsSuccessfulCursorWhenRecentSyncWasUnsuccessful(){

        Instant newCursorOne = Instant.parse("2026-12-20T12:01:00Z");
        Instant prevCursorOne = Instant.parse("2026-12-19T12:00:00Z");
        Instant startedAtOne = Instant.parse("2026-12-20T12:00:00Z");
        Instant syncFinishedAtOne = Instant.parse("2026-12-21T12:00:00Z");

        Instant prevCursorTwo = Instant.parse("2026-12-21T12:00:00Z");
        Instant startedAtTwo = Instant.parse("2026-12-21T12:00:00Z");
        Instant syncFinishedAtTwo = Instant.parse("2026-12-22T12:00:00Z");

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1234",
                "Payments"
        );

        SyncJob syncJob = new SyncJob(startedAtOne);
        SyncJob savedSyncJob = syncJobRepository.save(syncJob);

        SyncAttempt syncAttemptOne = new SyncAttempt(savedSyncJob, projectId, SourceIdentifier.JIRA, startedAtOne, prevCursorOne);
        syncAttemptOne.succeed(syncFinishedAtOne, newCursorOne);
        syncAttemptRepository.saveAndFlush(syncAttemptOne);

        SyncAttempt syncAttemptTwo = new SyncAttempt(savedSyncJob, projectId, SourceIdentifier.JIRA, startedAtTwo, prevCursorTwo);
        syncAttemptTwo.failed(syncFinishedAtTwo, "Issue");
        syncAttemptRepository.saveAndFlush(syncAttemptTwo);

        Instant result = syncAttemptService.getLastSuccessfulCursor(projectId, SourceIdentifier.JIRA);

        assertEquals(newCursorOne, result);
    }

    @Test
    void getLastSuccessfulCursorReturnsTheCorrectProjectsSyncCursor(){

        Instant startedAtSync = Instant.parse("2026-12-19T12:00:00Z");

        Instant prevCursorPayments = Instant.parse("2026-12-19T12:00:00Z");
        Instant newCursorPayments = Instant.parse("2026-12-20T12:01:00Z");
        Instant startedAtPayments = Instant.parse("2026-12-20T12:00:00Z");
        Instant syncFinishedAtPayment = Instant.parse("2026-12-21T12:00:00Z");

        Instant prevCursorPension = Instant.parse("2026-12-25T12:00:00Z");
        Instant newCursorPension = Instant.parse("2026-12-25T12:01:00Z");
        Instant startedAtPension = Instant.parse("2026-12-25T12:00:00Z");
        Instant syncFinishedAtPension = Instant.parse("2026-12-25T12:00:00Z");

        // Team

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectPaymentsId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id ,jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1444",
                "Payments"
        );

        Long projectPensionId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id ,jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1445",
                "Pension"
        );

        // Each Project has one Sync Attempt

        SyncJob syncJob = new SyncJob(startedAtSync);
        SyncJob savedSyncJob = syncJobRepository.save(syncJob);

        SyncAttempt syncAttemptPayment = new SyncAttempt(savedSyncJob, projectPaymentsId, SourceIdentifier.JIRA, startedAtPayments, prevCursorPayments);
        syncAttemptPayment.succeed(syncFinishedAtPayment, newCursorPayments);
        syncAttemptRepository.saveAndFlush(syncAttemptPayment);

        SyncAttempt syncAttemptPension = new SyncAttempt(savedSyncJob, projectPensionId, SourceIdentifier.JIRA, startedAtPension, prevCursorPension);
        syncAttemptPension.succeed(syncFinishedAtPension, newCursorPension);
        syncAttemptRepository.saveAndFlush(syncAttemptPension);

        Instant paymentCursor = syncAttemptService.getLastSuccessfulCursor(projectPaymentsId, SourceIdentifier.JIRA);
        Instant pensionCursor = syncAttemptService.getLastSuccessfulCursor(projectPensionId, SourceIdentifier.JIRA);

        assertEquals(newCursorPayments, paymentCursor);
        assertEquals(newCursorPension, pensionCursor);
    }

    @Test
    void differentSourceReturnsCorrectNewCursor(){


        Instant startedAtSync = Instant.parse("2026-12-19T12:00:00Z");

        Instant prevCursorJira = Instant.parse("2026-12-19T12:00:00Z");
        Instant newCursorJira = Instant.parse("2026-12-20T12:01:00Z");
        Instant startedAtJira = Instant.parse("2026-12-20T12:00:00Z");
        Instant syncFinishedAtJira = Instant.parse("2026-12-21T12:00:00Z");

        Instant prevCursorTestrail = Instant.parse("2026-12-25T12:00:00Z");
        Instant newCursorTestrail = Instant.parse("2026-12-25T12:01:00Z");
        Instant startedAtTestrail = Instant.parse("2026-12-25T12:00:00Z");
        Instant syncFinishedAtTestrail = Instant.parse("2026-12-25T12:00:00Z");

        // Team

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectPaymentsId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id ,jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1444",
                "Payments"
        );

        SyncJob syncJob = new SyncJob(startedAtSync);
        syncJobRepository.save(syncJob);

        SyncAttempt syncAttemptJira = new SyncAttempt(syncJob, projectPaymentsId, SourceIdentifier.JIRA, startedAtJira, prevCursorJira);
        SyncAttempt syncAttemptTestrail = new SyncAttempt(syncJob, projectPaymentsId, SourceIdentifier.TESTRAIL, startedAtTestrail, prevCursorTestrail);

        syncAttemptJira.succeed(syncFinishedAtJira, newCursorJira);
        syncAttemptTestrail.succeed(syncFinishedAtTestrail, newCursorTestrail);

        syncAttemptRepository.saveAndFlush(syncAttemptJira);
        syncAttemptRepository.saveAndFlush(syncAttemptTestrail);

        Instant cursorJira = syncAttemptService.getLastSuccessfulCursor(projectPaymentsId, SourceIdentifier.JIRA);
        Instant cursorTestrail = syncAttemptService.getLastSuccessfulCursor(projectPaymentsId, SourceIdentifier.TESTRAIL);

        assertEquals(newCursorJira, cursorJira);
        assertEquals(newCursorTestrail, cursorTestrail);
        assertNotEquals(newCursorJira, cursorTestrail);
        assertNotEquals(newCursorTestrail, cursorJira);
    }

    @Test
    void serviceReturnsNullWhenOnlyFailedSyncs(){
        Instant prevCursor = Instant.parse("2026-12-19T12:00:00Z");
        Instant newCursor = Instant.parse("2026-12-20T12:01:00Z");
        Instant startedAt = Instant.parse("2026-12-20T12:00:00Z");
        Instant syncFinishedAt = Instant.parse("2026-12-21T12:00:00Z");

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectPaymentsId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id ,jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1444",
                "Payments"
        );

        SyncJob syncJob = new SyncJob(startedAt);
        syncJobRepository.save(syncJob);

        SyncAttempt syncAttempt1 = new SyncAttempt(syncJob, projectPaymentsId, SourceIdentifier.JIRA, startedAt, prevCursor);
        SyncAttempt syncAttempt2 = new SyncAttempt(syncJob, projectPaymentsId, SourceIdentifier.TESTRAIL, startedAt, prevCursor);
        SyncAttempt syncAttempt3 = new SyncAttempt(syncJob, projectPaymentsId, SourceIdentifier.JIRA, startedAt, prevCursor);

        syncAttempt1.failed(syncFinishedAt, "issue 1");
        syncAttempt2.failed(syncFinishedAt, "issue 2");
        syncAttempt3.failed(syncFinishedAt, "issue 3");

        syncAttemptRepository.saveAndFlush(syncAttempt1);
        syncAttemptRepository.saveAndFlush(syncAttempt2);
        syncAttemptRepository.saveAndFlush(syncAttempt3);

        Instant nullOptionalSync1 = syncAttemptService.getLastSuccessfulCursor(projectPaymentsId, SourceIdentifier.JIRA);
        Instant nullOptionalSync2 = syncAttemptService.getLastSuccessfulCursor(projectPaymentsId, SourceIdentifier.TESTRAIL);

        assertEquals(null, nullOptionalSync1);
        assertEquals(null, nullOptionalSync2);

    }

    @Test
    void startSyncAttemptNoSuchElement(){
        Instant prevCursor = Instant.parse("2026-12-19T12:00:00Z");
        Instant startedAt = Instant.parse("2026-12-20T12:00:00Z");

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectPaymentsId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id ,jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1444",
                "Payments"
        );

        SyncJob syncJob = new SyncJob(startedAt);
        syncJobRepository.save(syncJob);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, projectPaymentsId, SourceIdentifier.JIRA, startedAt, prevCursor);

        assertThrows(NoSuchElementException.class,
                () -> syncAttemptService.startSyncAttempt(123L, projectPaymentsId, SourceIdentifier.JIRA)
        );
    }

    @Test
    void startSyncAttemptSuccessful(){
        Instant prevCursor = Instant.parse("2026-12-19T12:00:00Z");
        Instant currentCursor = Instant.parse("2026-12-21T12:05:00Z");
        Instant startedAt = Instant.parse("2026-12-20T12:00:00Z");
        Instant finishedAt = Instant.parse("2026-12-22T12:00:00Z");

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectPaymentsId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id ,jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1444",
                "Payments"
        );

        SyncJob syncJob = new SyncJob(startedAt);
        syncJobRepository.save(syncJob);

        SyncAttempt syncAttempt = new SyncAttempt(syncJob, projectPaymentsId, SourceIdentifier.JIRA, startedAt, prevCursor);
        SyncAttemptDto syncAttemptDto = syncAttemptService.startSyncAttempt(syncJob.getId(), projectPaymentsId, SourceIdentifier.JIRA);

        SyncAttempt synced = syncAttemptRepository.getReferenceById(syncAttemptDto.id());

        assertEquals(SyncJobStatus.RUNNING, synced.getStatus());
    }


    @Test
    void startSyncAttemptStatusNotRunning() {
        Instant prevCursor = Instant.parse("2026-12-19T12:00:00Z");
        Instant currentCursor = Instant.parse("2026-12-21T12:05:00Z");
        Instant startedAt = Instant.parse("2026-12-20T12:00:00Z");
        Instant finishedAt = Instant.parse("2026-12-22T12:00:00Z");

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectPaymentsId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id ,jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1444",
                "Payments"
        );

        SyncJob syncJob = new SyncJob(startedAt);
        SyncJob savedSyncJob = syncJobRepository.save(syncJob);
        syncJob.complete(SyncJobStatus.SUCCESSFUL, finishedAt);

        assertThrows(IllegalStateException.class,
                () -> syncAttemptService.startSyncAttempt(
                        savedSyncJob.getId(),
                        projectPaymentsId,
                        SourceIdentifier.JIRA
                )
        );

    }

    @Test
    void succeedSyncAttemptHappy(){
        Instant currentCursor = Instant.parse("2026-12-21T12:05:00Z");
        Instant startedAt = Instant.parse("2026-12-20T12:00:00Z");

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectPaymentsId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id ,jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1444",
                "Payments"
        );

        SyncJob syncJob = new SyncJob(startedAt);
        SyncJob savedSyncJob = syncJobRepository.save(syncJob);

        SyncAttemptDto syncAttemptDto = syncAttemptService.startSyncAttempt(savedSyncJob.getId(), projectPaymentsId, SourceIdentifier.JIRA);
        SyncAttemptDto syncAttemptDtoSuceed = syncAttemptService.succeedSyncAttempt(syncAttemptDto.id(), currentCursor);

        assertEquals(SyncJobStatus.SUCCESSFUL, syncAttemptDtoSuceed.status());
        assertEquals(currentCursor, syncAttemptDtoSuceed.newCursor());
        assertEquals(SourceIdentifier.JIRA, syncAttemptDtoSuceed.sourceIdentifier());

        entityManager.flush();
        entityManager.clear();

        SyncAttempt persistedAttempt = syncAttemptRepository
                .findById(syncAttemptDto.id())
                .orElseThrow();


        assertEquals(SyncJobStatus.SUCCESSFUL, persistedAttempt.getStatus());
        assertEquals(currentCursor, persistedAttempt.getNewCursor());
        assertEquals(SourceIdentifier.JIRA, persistedAttempt.getSourceIdentifier());
        assertNull(persistedAttempt.getPrevCursor());
        assertNull(persistedAttempt.getError());
        assertNotNull(persistedAttempt.getFinishedAt());
        assertFalse(persistedAttempt.getFinishedAt().isBefore(persistedAttempt.getStartedAt()));
    }

    @Test
    void failedSyncAttemptHappy(){
        Instant currentCursor = Instant.parse("2026-12-21T12:05:00Z");
        Instant startedAt = Instant.parse("2026-12-20T12:00:00Z");

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectPaymentsId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id ,jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1444",
                "Payments"
        );

        SyncJob syncJob = new SyncJob(startedAt);
        SyncJob savedSyncJob = syncJobRepository.save(syncJob);

        SyncAttemptDto syncAttemptDto = syncAttemptService.startSyncAttempt(savedSyncJob.getId(), projectPaymentsId, SourceIdentifier.JIRA);
        SyncAttemptDto syncAttemptDtoFailed = syncAttemptService.failedSyncAttempt(syncAttemptDto.id(), "This is the issue");

        assertEquals(SyncJobStatus.FAILED, syncAttemptDtoFailed.status());
        assertNotEquals(currentCursor, syncAttemptDtoFailed.newCursor());
        assertEquals(SourceIdentifier.JIRA, syncAttemptDtoFailed.sourceIdentifier());

        entityManager.flush();
        entityManager.clear();

        SyncAttempt persistedAttempt = syncAttemptRepository
                .findById(syncAttemptDto.id())
                .orElseThrow();


        assertEquals(SyncJobStatus.FAILED, persistedAttempt.getStatus());
        assertNotEquals(currentCursor, persistedAttempt.getNewCursor());
        assertEquals(SourceIdentifier.JIRA, persistedAttempt.getSourceIdentifier());
        assertEquals("This is the issue", persistedAttempt.getError());
        assertNotNull(persistedAttempt.getFinishedAt());
    }

    @Test
    void startSyncAttemptAfterSuccess(){
        Instant currentCursor = Instant.parse("2026-12-21T12:05:00Z");
        Instant newCurrentCursor = Instant.parse("2026-12-21T12:05:00Z");
        Instant startedAt = Instant.parse("2026-12-20T12:00:00Z");

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectPaymentsId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id ,jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1444",
                "Payments"
        );

        SyncJob syncJob = new SyncJob(startedAt);
        SyncJob savedSyncJob = syncJobRepository.save(syncJob);

        SyncAttemptDto syncAttemptDto = syncAttemptService.startSyncAttempt(savedSyncJob.getId(), projectPaymentsId, SourceIdentifier.JIRA);
        syncAttemptService.succeedSyncAttempt(syncAttemptDto.id(), currentCursor);

        SyncAttemptDto syncAttemptDto1 = syncAttemptService.startSyncAttempt(savedSyncJob.getId(), projectPaymentsId, SourceIdentifier.JIRA);
        SyncAttemptDto syncAttempt = syncAttemptService.succeedSyncAttempt(syncAttemptDto1.id(), newCurrentCursor);

        assertEquals(currentCursor, syncAttempt.prevCursor());
        assertEquals(newCurrentCursor, syncAttempt.newCursor());
    }

    @Test
    void startSyncAttemptAfterFailed(){
        Instant currentCursor = Instant.parse("2026-12-21T12:05:00Z");
        Instant newCurrentCursor = Instant.parse("2026-12-21T12:05:00Z");
        Instant startedAt = Instant.parse("2026-12-20T12:00:00Z");

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectPaymentsId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id ,jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "1444",
                "Payments"
        );

        SyncJob syncJob = new SyncJob(startedAt);
        SyncJob savedSyncJob = syncJobRepository.save(syncJob);

        SyncAttemptDto syncAttemptDto = syncAttemptService.startSyncAttempt(savedSyncJob.getId(), projectPaymentsId, SourceIdentifier.JIRA);
        syncAttemptService.failedSyncAttempt(syncAttemptDto.id(), "Reason");

        SyncAttemptDto syncAttemptDto1 = syncAttemptService.startSyncAttempt(savedSyncJob.getId(), projectPaymentsId, SourceIdentifier.JIRA);
        SyncAttemptDto syncAttempt = syncAttemptService.succeedSyncAttempt(syncAttemptDto1.id(), newCurrentCursor);

        assertEquals(null, syncAttempt.prevCursor());
        assertEquals(newCurrentCursor, syncAttempt.newCursor());
    }
}