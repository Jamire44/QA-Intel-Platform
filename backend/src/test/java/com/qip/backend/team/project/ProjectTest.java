package com.qip.backend.team.project;

import com.qip.backend.team.entity.Project;
import com.qip.backend.team.entity.Team;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ProjectTest {

    private Team team = new Team("1234", "Alignment");

    @Test
    void projectObjectCreatedCorrectly(){
        Project project = new Project(team, "1234", "Payments");

        assertEquals(team, project.getTeam());
        assertEquals("1234", project.getJiraId());
        assertEquals("Payments", project.getName());
    }

    @Test
    void projectObjectRejectsWhenJiraIdIsNull(){
        assertThrows(IllegalArgumentException.class,
                () -> new Project(team,null, "Alignment")
        );
    }

    @Test
    void projectObjectRejectsWhenJiraIdIsEmpty(){
        assertThrows(IllegalArgumentException.class,
                () -> new Project(team,"", "Alignment")
        );
    }

    @Test
    void projectObjectRejectsWhenNameIsNull(){
        assertThrows(IllegalArgumentException.class,
                () -> new Project(team,"1234", null)
        );
    }

    @Test
    void projectObjectRejectsWhenNameIsEmpty(){
        assertThrows(IllegalArgumentException.class,
                () -> new Project(team,"1234", "")
        );
    }

    @Test
    void projectObjectRejectsWhenTeamIsNull(){
        assertThrows(IllegalArgumentException.class,
                () -> new Project(null,"1234", "")
        );
    }

}
