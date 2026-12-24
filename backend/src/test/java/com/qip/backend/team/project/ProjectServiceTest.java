package com.qip.backend.team.project;

import com.qip.backend.team.DTOs.ProjectDto;
import com.qip.backend.team.entity.Project;
import com.qip.backend.team.repository.ProjectRepository;
import com.qip.backend.team.service.ProjectService;
import com.qip.backend.team.service.TeamService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:postgresql://localhost:5434/qip_test")
@Transactional
public class ProjectServiceTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    ProjectService projectService;

    @Autowired
    ProjectRepository projectRepository;

    @Autowired
    TeamService teamService;

    @Autowired
    EntityManager entityManager;

    @Test
    void addProjectHappy(){
        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        entityManager.flush();
        entityManager.clear();

        ProjectDto projectDto = projectService.addProject(teamId, "1234", "Payments");

        Project project = projectRepository.findById(projectDto.id()).orElseThrow();

        assertEquals("1234", projectDto.jiraId());
        assertEquals("Payments", projectDto.name());
        assertEquals("1234", project.getJiraId());
        assertEquals("Payments", project.getName());

    }

    @Test
    void getAllProjectsHappy(){

        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        jdbcTemplate.update(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?)",
                teamId,
                "5678",
                "Payments"
        );

        jdbcTemplate.update(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?)",
                teamId,
                "5679",
                "Pensions"
        );

        jdbcTemplate.update(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?)",
                teamId,
                "5680",
                "Insurance"
        );

        entityManager.flush();
        entityManager.clear();

        assertTrue(projectService.getAllProjects().stream().anyMatch(project -> project.jiraId().equals("5678") && project.name().equals("Payments")));
        assertTrue(projectService.getAllProjects().stream().anyMatch(project -> project.jiraId().equals("5679") && project.name().equals("Pensions")));
        assertTrue(projectService.getAllProjects().stream().anyMatch(project -> project.jiraId().equals("5680") && project.name().equals("Insurance")));

    }

    @Test
    void findProjectByIdHappy(){
        Long teamId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        jdbcTemplate.update(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?)",
                teamId,
                "5678",
                "Payments"
        );

        Long pensionId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                teamId,
                "5679",
                "Pensions"
        );

        jdbcTemplate.update(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?)",
                teamId,
                "5680",
                "Insurance"
        );

        entityManager.flush();
        entityManager.clear();

        assertEquals("5679", projectService.getProjectById(pensionId).jiraId());
        assertEquals("Pensions", projectService.getProjectById(pensionId).name());
    }

    @Test
    void getAllProjectReturnsEmptyListWhenNoProject(){
        assertTrue(projectService.getAllProjects().isEmpty());
    }

    @Test
    void findProjectByIdReturnsErrorWhenNoProjectMatchesId(){
        assertThrows(NoSuchElementException.class,
                () -> projectService.getProjectById(1L)
        );
    }

    @Test
    void findProjectByIdReturnsErrorWhenProjectAddedButRemoved(){
        Long alignmentId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        Long projectId = jdbcTemplate.queryForObject(
                "INSERT INTO project (team_id, jira_id, name) VALUES (?, ?, ?) RETURNING id",
                Long.class,
                alignmentId,
                "9876",
                "Payments"
        );

        entityManager.flush();
        entityManager.clear();

        ProjectDto projectDto = projectService.getProjectById(projectId);

        assertEquals("9876", projectDto.jiraId());

        projectService.removeProjectById(projectDto.id());

        assertThrows(NoSuchElementException.class,
                () -> projectService.getProjectById(projectId));
    }
}
