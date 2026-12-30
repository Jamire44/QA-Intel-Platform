package com.qip.backend.sync;

import com.qip.backend.sync.jira.JiraReleaseDto;
import com.qip.backend.sync.jira.JiraTranslator;
import com.qip.backend.team.entity.Project;
import com.qip.backend.team.entity.Release;
import com.qip.backend.team.entity.Team;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class JiraTranslatorTests {

    @Test
    void validJiraRelease(){

        LocalDate localDate = LocalDate.now();

        Team team = new Team("1010", "Alignment");

        Project project = new Project(team, "2020", "Cash Payments");

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto("9090", "Release 1.0", localDate, false, "123");

        JiraTranslator jiraTranslator = new JiraTranslator();


        Release release = jiraTranslator.translateJiraRelease(jiraReleaseDto, project);

        assertNotNull(release);
        assertEquals("9090", release.getJiraId());
        assertEquals("Release 1.0", release.getName());
        assertEquals(localDate, release.getPlannedReleaseDate());
        assertFalse(release.isReleased());
        assertEquals(project.getId(), release.getProject().getId());
    }

    @Test
    void noPlannedReleaseDate(){

        Team team = new Team("1010", "Alignment");

        Project project = new Project(team, "2020", "Cash Payments");

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto("9090", "Release 1.0", null, false, "123");

        JiraTranslator jiraTranslator = new JiraTranslator();


        Release release = jiraTranslator.translateJiraRelease(jiraReleaseDto, project);

        assertNotNull(release);
        assertEquals("9090", release.getJiraId());
        assertEquals("Release 1.0", release.getName());
        assertNull(release.getPlannedReleaseDate());
        assertFalse(release.isReleased());
        assertEquals(project.getId(), release.getProject().getId());

    }

    @Test
    void alreadyReleased(){

        LocalDate localDate = LocalDate.now();

        Team team = new Team("1010", "Alignment");

        Project project = new Project(team, "2020", "Cash Payments");

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto("9090", "Release 1.0", localDate, true, "123");

        JiraTranslator jiraTranslator = new JiraTranslator();


        Release release = jiraTranslator.translateJiraRelease(jiraReleaseDto, project);

        assertNotNull(release);
        assertEquals("9090", release.getJiraId());
        assertEquals("Release 1.0", release.getName());
        assertEquals(localDate, release.getPlannedReleaseDate());
        assertTrue(release.isReleased());
        assertEquals(project.getId(), release.getProject().getId());

    }

    @Test
    void missingJiraId(){

        LocalDate localDate = LocalDate.now();

        Team team = new Team("1010", "Alignment");

        Project project = new Project(team, "2020", "Cash Payments");

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto(null, "Release 1.0", localDate, false, "123");

        JiraTranslator jiraTranslator = new JiraTranslator();


        assertThrows(IllegalArgumentException.class,
                () -> jiraTranslator.translateJiraRelease(jiraReleaseDto, project)
        );
    }

    @Test
    void missingProject(){

        LocalDate localDate = LocalDate.now();

        Team team = new Team("1010", "Alignment");

        Project project = new Project(team, "2020", "Cash Payments");

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto("3030", "Release 1.0", localDate, false, null);

        JiraTranslator jiraTranslator = new JiraTranslator();


        assertThrows(IllegalArgumentException.class,
                () -> jiraTranslator.translateJiraRelease(jiraReleaseDto, null)
        );
    }

    @Test
    void missingReleasedStatus(){

        LocalDate localDate = LocalDate.now();

        Team team = new Team("1010", "Alignment");

        Project project = new Project(team, "2020", "Cash Payments");

        JiraReleaseDto jiraReleaseDto = new JiraReleaseDto("3030", "Release 1.0", localDate, null, project.getId().toString());

        JiraTranslator jiraTranslator = new JiraTranslator();

        assertThrows(IllegalArgumentException.class,
                () -> jiraTranslator.translateJiraRelease(jiraReleaseDto, project)
        );
    }


}
