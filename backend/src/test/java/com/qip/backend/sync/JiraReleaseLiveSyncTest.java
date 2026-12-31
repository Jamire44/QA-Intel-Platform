package com.qip.backend.sync;

import com.qip.backend.sync.jira.JiraSyncService;
import com.qip.backend.team.entity.Release;
import com.qip.backend.team.repository.ReleaseRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest(properties = "spring.datasource.url=jdbc:postgresql://localhost:5434/qip_test")
@Transactional
@EnabledIfEnvironmentVariable(named = "RUN_LIVE_JIRA_TESTS", matches = "true")
public class JiraReleaseLiveSyncTest {

    @Autowired
    private JiraSyncService jiraSyncService;

    @Autowired
    private ReleaseRepository releaseRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Test
    void syncPaymentsReleasesWithoutCreatingDuplicates(){

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "live-test-alignment",
                "Alignment"
        );

        Long projectId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "10000",
                "Payments"
        );

        Long initialAmount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM release WHERE project_id = ?",
                Long.class,
                projectId
        );

        assertEquals(0L, initialAmount);

        jiraSyncService.syncReleasesForProject("10000");

        entityManager.flush();
        entityManager.clear();

        List<Long> firstSyncIds = jdbcTemplate.queryForList(
                "SELECT id FROM release WHERE project_id = ? ORDER BY jira_id",
                Long.class,
                projectId
        );

        assertEquals(4, firstSyncIds.size());

        Release release = releaseRepository.findByJiraId("10001").orElseThrow();

        assertEquals("QIP 1.1", release.getName());
        assertEquals(LocalDate.of(2027, 1, 15), release.getPlannedReleaseDate());
        assertFalse(release.isReleased());
        assertEquals(projectId, release.getProject().getId());

        jiraSyncService.syncReleasesForProject("10000");

        entityManager.flush();
        entityManager.clear();

        List<Long> secondSyncIds = jdbcTemplate.queryForList(
                "SELECT id FROM release WHERE project_id = ? ORDER BY jira_id",
                Long.class,
                projectId
        );

        assertEquals(4, secondSyncIds.size());
        assertEquals(firstSyncIds, secondSyncIds);

    }

}
