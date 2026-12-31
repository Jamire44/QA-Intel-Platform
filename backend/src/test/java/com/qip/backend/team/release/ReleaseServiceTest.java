package com.qip.backend.team.release;

import com.qip.backend.sync.jira.JiraReleaseDto;
import com.qip.backend.team.DTOs.ReleaseDto;
import com.qip.backend.team.DTOs.UpdateReleaseRequest;
import com.qip.backend.team.entity.Release;
import com.qip.backend.team.repository.ReleaseRepository;
import com.qip.backend.team.service.ReleaseService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:postgresql://localhost:5434/qip_test")
@Transactional
public class ReleaseServiceTest {

    @Autowired
    ReleaseRepository releaseRepository;

    @Autowired
    ReleaseService releaseService;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    EntityManager entityManager;


    LocalDate time = LocalDate.now();

    @Test
    void createReleaseSuccessful(){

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
                "5678",
                "Payments"
        );

        ReleaseDto releaseDto = releaseService.createRelease("5465", "Release 1.0", time, false, projectId);

        entityManager.flush();
        entityManager.clear();

        Release release = releaseRepository.findById(releaseDto.id()).orElseThrow();

        assertEquals("5465", release.getJiraId());
        assertEquals("Release 1.0", release.getName());
        assertEquals(time, release.getPlannedReleaseDate());
        assertFalse(release.isReleased());
        assertEquals(projectId, release.getProject().getId());
    }

    @Test
    void createReleaseProjectDoesntExist(){
        assertThrows(NoSuchElementException.class,
                () -> releaseService.createRelease("5465", "Release 1.0", time, false, 1L)
        );
    }

    @Test
    void createReleaseWithoutPlannedDate(){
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
                "5678",
                "Payments"
        );

        ReleaseDto releaseDto = releaseService.createRelease("5465", "Release 1.0", null, false, projectId);

        Release release = releaseRepository.findById(releaseDto.id()).orElseThrow();

        entityManager.flush();
        entityManager.clear();

        assertEquals("5465", release.getJiraId());
        assertEquals("Release 1.0", release.getName());
        assertEquals(null, release.getPlannedReleaseDate());
        assertFalse(release.isReleased());
        assertEquals(projectId, release.getProject().getId());
    }

    @Test
    void createReleaseProjectIsCorrectProject(){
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
                "5678",
                "Payments"
        );

        ReleaseDto releaseDto = releaseService.createRelease("5465", "Release 1.0", time, false, projectId);

        entityManager.flush();
        entityManager.clear();

        Release release = releaseRepository.findById(releaseDto.id()).orElseThrow();

        assertEquals("5678", release.getProject().getJiraId());
        assertEquals("Payments", release.getProject().getName());
        assertEquals(teamId, release.getProject().getTeam().getId());
        assertEquals(projectId, release.getProject().getId());
    }


    @Test
    void getAllReleasesSuccessful(){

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
                "5678",
                "Payments"
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "1010",
                "Release 1",
                time,
                false,
                projectId
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "2020",
                "Release 1.0.1",
                time,
                false,
                projectId
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "3030",
                "Release 4.0",
                time,
                true,
                projectId
        );

        entityManager.flush();
        entityManager.clear();

        List<ReleaseDto> releases = releaseService.getAllReleases();

        assertEquals(3, releases.size());
        assertTrue(releases.stream().anyMatch(
                r ->
                        r.jiraId().equals("1010") &&
                        !r.isReleased() &&
                        r.name().equals("Release 1") &&
                        r.plannedReleaseDate().equals(time) &&
                        r.projectId().equals(projectId)));

        assertTrue(releases.stream().anyMatch(
                r ->
                        r.jiraId().equals("2020") &&
                                !r.isReleased() &&
                                r.name().equals("Release 1.0.1") &&
                                r.plannedReleaseDate().equals(time) &&
                                r.projectId().equals(projectId)));

        assertTrue(releases.stream().anyMatch(
                r ->
                        r.jiraId().equals("3030") &&
                                r.isReleased() &&
                                r.name().equals("Release 4.0") &&
                                r.plannedReleaseDate().equals(time) &&
                                r.projectId().equals(projectId)));

    }

    @Test
    void getAllReleasesEmptyList(){
        assertTrue(releaseService.getAllReleases().isEmpty());
    }

    @Test
    void getReleaseByIdSuccessful(){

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
                "5678",
                "Payments"
        );

        Long releaseId = jdbcTemplate.queryForObject(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?) RETURNING id",
                Long.class,
                "1010",
                "Release 1",
                time,
                false,
                projectId
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "2020",
                "Release 1.0.1",
                time,
                false,
                projectId
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "3030",
                "Release 4.0",
                time,
                true,
                projectId
        );

        entityManager.flush();
        entityManager.clear();

        ReleaseDto release = releaseService.getReleaseById(releaseId);

        assertEquals("1010", release.jiraId());
        assertEquals("Release 1", release.name());
        assertEquals(time, release.plannedReleaseDate());
        assertFalse(release.isReleased());

    }

    @Test
    void getReleaseByIdWhenIdDoesntExist(){
        assertThrows(NoSuchElementException.class,
                () -> releaseService.getReleaseById(1L));
    }

    @Test
    void updateReleaseSuccessful(){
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
                "5678",
                "Payments"
        );

        Long releaseId = jdbcTemplate.queryForObject(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?) RETURNING id",
                Long.class,
                "1010",
                "Release 1",
                time,
                false,
                projectId
        );

        entityManager.flush();
        entityManager.clear();

        LocalDate newTime = time.plusDays(7);

        UpdateReleaseRequest updateReleaseRequest = new UpdateReleaseRequest("Release 2.0", newTime, true);

        ReleaseDto releaseDto = releaseService.updateRelease(releaseId, updateReleaseRequest);

        assertEquals("Release 2.0", releaseDto.name());
        assertEquals(newTime, releaseDto.plannedReleaseDate());
        assertTrue(releaseDto.isReleased());
        assertEquals("1010", releaseDto.jiraId());

        Release release = releaseRepository.findById(releaseId).orElseThrow();

        entityManager.flush();
        entityManager.clear();

        assertEquals("Release 2.0", release.getName());
        assertEquals(newTime, release.getPlannedReleaseDate());
        assertTrue(release.isReleased());
        assertEquals("1010", release.getJiraId());
        assertEquals(projectId, release.getProject().getId());

    }

    @Test
    void getAllReleasesByProjectId(){
        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectIdPayments = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "5678",
                "Payments"
        );

        Long projectIdPension = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "5679",
                "Pensions"
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "1010",
                "Release 1",
                time,
                false,
                projectIdPayments
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "2020",
                "Release 1.0.1",
                time,
                false,
                projectIdPayments
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "3030",
                "Release 4.0",
                time,
                true,
                projectIdPension
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "4040",
                "Release 4.0.1",
                time,
                true,
                projectIdPension
        );

        entityManager.flush();
        entityManager.clear();

        List<ReleaseDto> releasesPayments = releaseService.getReleasesBelongingToProjectById(projectIdPayments);
        List<ReleaseDto> releasesPensions = releaseService.getReleasesBelongingToProjectById(projectIdPension);

        assertEquals(2, releasesPayments.size());
        assertEquals(2, releasesPensions.size());
        assertTrue(releasesPayments.stream().anyMatch(
                r ->
                        r.jiraId().equals("1010") &&
                                !r.isReleased() &&
                                r.name().equals("Release 1") &&
                                r.plannedReleaseDate().equals(time) &&
                                r.projectId().equals(projectIdPayments)));

        assertTrue(releasesPayments.stream().anyMatch(
                r ->
                        r.jiraId().equals("2020") &&
                                !r.isReleased() &&
                                r.name().equals("Release 1.0.1") &&
                                r.plannedReleaseDate().equals(time) &&
                                r.projectId().equals(projectIdPayments)));

        assertTrue(releasesPensions.stream().anyMatch(
                r ->
                        r.jiraId().equals("3030") &&
                                r.isReleased() &&
                                r.name().equals("Release 4.0") &&
                                r.plannedReleaseDate().equals(time) &&
                                r.projectId().equals(projectIdPension)));

        assertTrue(releasesPensions.stream().anyMatch(
                r ->
                        r.jiraId().equals("4040") &&
                                r.isReleased() &&
                                r.name().equals("Release 4.0.1") &&
                                r.plannedReleaseDate().equals(time) &&
                                r.projectId().equals(projectIdPension)));

    }

    @Test
    void getReleasesByProjectIdWhenIdDoesntExist(){
        assertTrue(releaseService.getReleasesBelongingToProjectById(1L).isEmpty());
    }

    @Test
    void getReleaseByJiraId(){
        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectIdPayments = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "5678",
                "Payments"
        );

        Long projectIdPension = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "5679",
                "Pensions"
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "1010",
                "Release 1",
                time,
                false,
                projectIdPayments
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "2020",
                "Release 1.0.1",
                time,
                false,
                projectIdPayments
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "3030",
                "Release 4.0",
                time,
                true,
                projectIdPension
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "4040",
                "Release 4.0.1",
                time,
                true,
                projectIdPension
        );

        entityManager.flush();
        entityManager.clear();

        ReleaseDto release = releaseService.findReleaseByJiraId("3030");

        assertEquals("3030", release.jiraId());
        assertTrue(release.isReleased());
        assertEquals("Release 4.0", release.name());
        assertEquals(time, release.plannedReleaseDate());
        assertEquals(projectIdPension, release.projectId());
    }

    @Test
    void getReleaseByJiraIdWhenIdDoesntExist() {
        assertThrows(NoSuchElementException.class,
                () -> releaseService.findReleaseByJiraId("1")
        );
    }

    @Test
    void UpdateNonexistentRelease(){

        UpdateReleaseRequest updateReleaseRequest = new UpdateReleaseRequest("Release 2.1.2", time, false);

        assertThrows(NoSuchElementException.class,
                () -> releaseService.updateRelease(-1L, updateReleaseRequest)
        );
    }

    @Test
    void UpdateWithBlankNameThrowsError(){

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
                "5678",
                "Payments"
        );

        Long releaseId = jdbcTemplate.queryForObject(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?) RETURNING id",
                Long.class,
                "1010",
                "Release 1",
                time,
                false,
                projectId
        );

        UpdateReleaseRequest updateReleaseRequest = new UpdateReleaseRequest("", time, false);

        assertThrows(IllegalArgumentException.class,
                () -> releaseService.updateRelease(releaseId, updateReleaseRequest)
        );
    }

    @Test
    void updatePlannedDateToNull(){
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
                "5678",
                "Payments"
        );

        Long releaseId = jdbcTemplate.queryForObject(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?) RETURNING id",
                Long.class,
                "1010",
                "Release 1",
                time,
                false,
                projectId
        );

        entityManager.flush();
        entityManager.clear();

        LocalDate newTime = time.plusDays(7);

        UpdateReleaseRequest updateReleaseRequest = new UpdateReleaseRequest("Release 2.0", null, true);

        ReleaseDto releaseDto = releaseService.updateRelease(releaseId, updateReleaseRequest);

        assertEquals("Release 2.0", releaseDto.name());
        assertEquals(null, releaseDto.plannedReleaseDate());
        assertTrue(releaseDto.isReleased());
        assertEquals("1010", releaseDto.jiraId());

        Release release = releaseRepository.findById(releaseId).orElseThrow();

        entityManager.flush();
        entityManager.clear();

        assertEquals("Release 2.0", release.getName());
        assertEquals(null, release.getPlannedReleaseDate());
        assertTrue(release.isReleased());
        assertEquals("1010", release.getJiraId());
        assertEquals(projectId, release.getProject().getId());
    }

    @Test
    void existingProjectWithNoReleases(){

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO TEAM (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1010",
                "Alignment"
        );

        Long projectId = jdbcTemplate.queryForObject(
                "INSERT INTO PROJECT (team_id, jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "0987",
                "Payments"
        );

        assertTrue(releaseService.getReleasesBelongingToProjectById(projectId).isEmpty());

    }


    @Test
    void upsertReleaseCreatesNewReleaseSuccess(){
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
                "5678",
                "Payments"
        );

        entityManager.flush();
        entityManager.clear();

        LocalDate newTime = time.plusDays(7);

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto("4040", "Release 1.0", newTime, false, "5678");

        Optional<Release> nonExistsRelease = releaseRepository.findByJiraId(jiraReleaseDto.jiraId());

        assertTrue(nonExistsRelease.isEmpty());

        releaseService.upsertRelease(jiraReleaseDto);

        entityManager.flush();
        entityManager.clear();

        Optional<Release> existsRelease = releaseRepository.findByJiraId(jiraReleaseDto.jiraId());

        assertTrue(existsRelease.isPresent());
        assertEquals("4040", existsRelease.get().getJiraId());
        assertEquals("Release 1.0", existsRelease.get().getName());
        assertEquals(newTime, existsRelease.get().getPlannedReleaseDate());
        assertFalse(existsRelease.get().isReleased());
        assertEquals(projectId, existsRelease.get().getProject().getId());
        assertNotNull(existsRelease.get().getId());

    }

    @Test
    void upsertReleaseDoesNotCreateDuplicate(){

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
                "5678",
                "Payments"
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "1010",
                "Release 1",
                time,
                false,
                projectId
        );

        entityManager.flush();
        entityManager.clear();

        LocalDate newTime = time.plusDays(7);

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto("1010", "Release 1.0", newTime, false, "5678");

        releaseService.upsertRelease(jiraReleaseDto);

        entityManager.flush();
        entityManager.clear();

        List<Release> releases = releaseRepository.findAllByProjectId(projectId);

        assertTrue(releases.size() == 1);
    }

    @Test
    void upsertReleaseUpdateExisting(){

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
                "5678",
                "Payments"
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "1010",
                "Release 1",
                time,
                false,
                projectId
        );

        entityManager.flush();
        entityManager.clear();

        LocalDate newTime = time.plusDays(7);

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto("1010", "Release 1.0", newTime, false, "5678");

        releaseService.upsertRelease(jiraReleaseDto);

        entityManager.flush();
        entityManager.clear();

        List<Release> releases = releaseRepository.findAllByProjectId(projectId);

        assertTrue(releases.stream().anyMatch(r -> r.getJiraId().equals("1010") && r.getName().equals("Release 1.0") && r.getPlannedReleaseDate().equals(newTime)));
    }


    @Test
    void upsertReleaseKeepsInternalId(){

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
                "5678",
                "Payments"
        );

        Long internalId = jdbcTemplate.queryForObject(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?) RETURNING id",
                Long.class,
                "1010",
                "Release 1",
                time,
                false,
                projectId
        );

        entityManager.flush();
        entityManager.clear();

        LocalDate newTime = time.plusDays(7);

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto("1010", "Release 1.0", newTime, false, "5678");

        releaseService.upsertRelease(jiraReleaseDto);

        entityManager.flush();
        entityManager.clear();

        List<Release> releases = releaseRepository.findAllByProjectId(projectId);

        assertTrue(releases.stream().anyMatch(r -> r.getId().equals(internalId)));
    }

    @Test
    void upsertReleaseFailsWhenProjectDoesNotExist(){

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
                "5678",
                "Payments"
        );

        jdbcTemplate.update(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?)",
                teamId,
                "7890",
                "Pensions"
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "1010",
                "Release 1",
                time,
                false,
                projectId
        );

        entityManager.flush();
        entityManager.clear();

        LocalDate newTime = time.plusDays(7);

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto("1010", "Release 1.0", newTime, false, "7890");

        assertThrows(IllegalStateException.class,
                () -> releaseService.upsertRelease(jiraReleaseDto)
        );

    }

    @Test
    void upsertReleaseFailsWhenProjectDoesNotMatch(){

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
                "5678",
                "Payments"
        );

        jdbcTemplate.update(
                "INSERT INTO release (jira_id, name, planned_release_date, released, project_id) VALUES (?, ?, ?, ?, ?)",
                "1010",
                "Release 1",
                time,
                false,
                projectId
        );

        entityManager.flush();
        entityManager.clear();

        LocalDate newTime = time.plusDays(7);

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto("1010", "Release 1.0", newTime, false, "7890");

        assertThrows(NoSuchElementException.class,
                () -> releaseService.upsertRelease(jiraReleaseDto)
        );

    }

}
