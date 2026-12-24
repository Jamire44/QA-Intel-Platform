package com.qip.backend.team.team;

import com.qip.backend.team.DTOs.TeamDto;
import com.qip.backend.team.entity.Team;
import com.qip.backend.team.repository.TeamRepository;
import com.qip.backend.team.service.TeamService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:postgresql://localhost:5434/qip_test")
@Transactional
public class TeamServiceTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    TeamService teamService;

    @Autowired
    TeamRepository teamRepository;

    @Autowired
    EntityManager entityManager;

    @Test
    void addTeamHappy(){
        TeamDto teamDto = teamService.addTeam("1234", "Alignment");

        entityManager.flush();
        entityManager.clear();

        Optional<Team> team = teamRepository.findById(teamDto.id());

        assertEquals("1234", teamDto.jiraId());
        assertEquals("Alignment", teamDto.name());

        assertEquals("1234", team.get().getJiraId());
        assertEquals("Alignment", team.get().getName());
    }

    @Test
    void getAllTeamsHappy(){

        jdbcTemplate.update(
                "INSERT INTO team (jira_id, name) VALUES (?, ?)",
                "1234",
                "Alignment"
        );

        jdbcTemplate.update(
                "INSERT INTO team (jira_id, name) VALUES (?, ?)",
                "1235",
                "Pension Renewals"
        );

        jdbcTemplate.update(
                "INSERT INTO team (jira_id, name) VALUES (?, ?)",
                "1236",
                "Payments"
        );

        jdbcTemplate.update(
                "INSERT INTO team (jira_id, name) VALUES (?, ?)",
                "1237",
                "Service Now"
        );

        entityManager.flush();
        entityManager.clear();

        List<TeamDto> teams = teamService.getAllTeams();

        assertEquals(4, teams.size());

        assertTrue(teams.stream().anyMatch(team -> team.jiraId().equals("1234") && team.name().equals("Alignment")));
        assertTrue(teams.stream().anyMatch(team -> team.jiraId().equals("1235") && team.name().equals("Pension Renewals")));
        assertTrue(teams.stream().anyMatch(team -> team.jiraId().equals("1236") && team.name().equals("Payments")));
        assertTrue(teams.stream().anyMatch(team -> team.jiraId().equals("1237") && team.name().equals("Service Now")));
    }

    @Test
    void findTeamByIdHappy(){

        jdbcTemplate.update(
                "INSERT INTO team (jira_id, name) VALUES (?, ?)",
                "1234",
                "Alignment"
        );

        jdbcTemplate.update(
                "INSERT INTO team (jira_id, name) VALUES (?, ?)",
                "1235",
                "Pension Renewals"
        );

        Long paymentsId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1236",
                "Payments"
        );

        jdbcTemplate.update(
                "INSERT INTO team (jira_id, name) VALUES (?, ?)",
                "1237",
                "Service Now"
        );

        entityManager.flush();
        entityManager.clear();


        TeamDto team = teamService.findTeamById(paymentsId);

        assertEquals("1236", team.jiraId());
        assertEquals("Payments", team.name());

    }

    @Test
    void getAllTeamsReturnsEmptyListWhenNoTeams(){
        assertTrue(teamService.getAllTeams().isEmpty());
    }

    @Test
    void findTeamByIdReturnsErrorWhenNoTeamMatchesId(){
        assertThrows(NoSuchElementException.class,
                () -> teamService.findTeamById(1L)
        );
    }

    @Test
    void findTeamByIdReturnsErrorWhenTeamAddedButRemoved(){

        Long alignmentId = jdbcTemplate.queryForObject(
                "INSERT INTO team (jira_id, name) VALUES (?, ?) RETURNING id",
                Long.class,
                "1234",
                "Alignment"
        );

        entityManager.flush();
        entityManager.clear();

        TeamDto teamDto = teamService.findTeamById(alignmentId);

        assertEquals("1234", teamDto.jiraId());

        teamService.removeTeamById(teamDto.id());

        assertThrows(NoSuchElementException.class,
                () -> teamService.findTeamById(alignmentId));
    }
}
