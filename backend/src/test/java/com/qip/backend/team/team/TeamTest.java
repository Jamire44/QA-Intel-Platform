package com.qip.backend.team.team;

import com.qip.backend.team.entity.Team;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TeamTest {

    @Test
    void teamObjectCreatedCorrectly(){
        Team team = new Team("1234", "Alignment");
        assertEquals("1234", team.getJiraId());
        assertEquals("Alignment", team.getName());
    }

    @Test
    void teamObjectRejectsWhenJiraIdIsNull(){
        assertThrows(IllegalArgumentException.class,
                () -> new Team(null, "Alignment")
        );
    }

    @Test
    void teamObjectRejectsWhenJiraIdIsEmpty(){

        String jiraId = "";

        assertThrows(IllegalArgumentException.class,
                () -> new Team(jiraId, "Alignment")
        );
    }

    @Test
    void teamObjectRejectsWhenNameIsNull(){
        assertThrows(IllegalArgumentException.class,
                () -> new Team("1234", null)
        );
    }

    @Test
    void teamObjectRejectsWhenNameIsEmpty(){

        String name = "";

        assertThrows(IllegalArgumentException.class,
                () -> new Team("1234", name)
        );
    }
}
