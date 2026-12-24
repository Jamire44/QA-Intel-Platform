package com.qip.backend.team.release;

import com.qip.backend.team.entity.Project;
import com.qip.backend.team.entity.Release;
import com.qip.backend.team.entity.Team;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class ReleaseTest {

    @Test
    void releaseCreatedSuccessfully(){

        LocalDate time = LocalDate.now();

        Team team = new Team("1234", "Alignment");
        Project project = new Project(team, "5678", "Payments");
        Release release = new Release("1010", "Release 2.0", time, false, project);

        assertEquals("1010", release.getJiraId());
        assertEquals("Release 2.0", release.getName());
        assertEquals(time, release.getPlannedReleaseDate());
        assertFalse(release.isReleased());
        assertEquals(project, release.getProject());

    }

    @Test
    void jiraIdIsNullReturnsError(){
        LocalDate time = LocalDate.now();

        Team team = new Team("1234", "Alignment");
        Project project = new Project(team, "5678", "Payments");

        assertThrows(IllegalArgumentException.class,
                () -> new Release(null, "Release 2.0", time, false, project)
        );
    }

    @Test
    void jiraIdIsEmptyReturnsError(){
        LocalDate time = LocalDate.now();

        Team team = new Team("1234", "Alignment");
        Project project = new Project(team, "5678", "Payments");

        assertThrows(IllegalArgumentException.class,
                () -> new Release("", "Release 2.0", time, false, project)
        );
    }

    @Test
    void nameIsNullReturnsError(){
        LocalDate time = LocalDate.now();

        Team team = new Team("1234", "Alignment");
        Project project = new Project(team, "5678", "Payments");

        assertThrows(IllegalArgumentException.class,
                () -> new Release("1010", null, time, false, project)
        );
    }

    @Test
    void nameIsEmptyReturnsError(){
        LocalDate time = LocalDate.now();

        Team team = new Team("1234", "Alignment");
        Project project = new Project(team, "5678", "Payments");

        assertThrows(IllegalArgumentException.class,
                () -> new Release("1010", "", time, false, project)
        );
    }

    @Test
    void projectIsNullReturnsError(){

        LocalDate time = LocalDate.now();

        assertThrows(IllegalArgumentException.class,
                () -> new Release("1010", null, time, false, null)
        );
    }


    @Test
    void updateSuccessful(){
        LocalDate time = LocalDate.now();

        Team team = new Team("1234", "Alignment");
        Project project = new Project(team, "5678", "Payments");
        Release release = new Release("1010", "Release 2.0", time, false, project);

        assertEquals("1010", release.getJiraId());
        assertEquals("Release 2.0", release.getName());
        assertEquals(time, release.getPlannedReleaseDate());
        assertFalse(release.isReleased());
        assertEquals(project, release.getProject());

        LocalDate timeNew = LocalDate.now();

        release.update("Release 3.0.1", timeNew, true);

        assertEquals("1010", release.getJiraId());
        assertEquals("Release 3.0.1", release.getName());
        assertEquals(timeNew, release.getPlannedReleaseDate());
        assertTrue(release.isReleased());
        assertEquals(project, release.getProject());

    }

    @Test
    void updateNameIsNullReturnsError(){
        LocalDate time = LocalDate.now();

        Team team = new Team("1234", "Alignment");
        Project project = new Project(team, "5678", "Payments");
        Release release = new Release("1010", "Release 2.0", time, false, project);

        LocalDate timeNew = LocalDate.now();


        assertThrows(IllegalArgumentException.class,
                () -> release.update(null, timeNew, true)
        );
    }

    @Test
    void updateNameIsBlankReturnsError(){
        LocalDate time = LocalDate.now();

        Team team = new Team("1234", "Alignment");
        Project project = new Project(team, "5678", "Payments");
        Release release = new Release("1010", "Release 2.0", time, false, project);

        LocalDate timeNew = LocalDate.now();


        assertThrows(IllegalArgumentException.class,
                () -> release.update("", timeNew, true)
        );
    }

}
