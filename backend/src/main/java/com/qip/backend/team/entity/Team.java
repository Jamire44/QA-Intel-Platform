package com.qip.backend.team.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "team")
public class Team {

    protected Team(){}

    public Team(String jiraId, String name) {

        if (jiraId == null || jiraId.isBlank())
            throw new IllegalArgumentException("Jira ID Can not be blank");

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name can not be blank");

        this.jiraId = jiraId;
        this.name = name;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "jira_id", nullable = false)
    private String jiraId;

    @Column(name = "name", nullable = false)
    private String name;

    public Long getId() {
        return id;
    }

    public String getJiraId() {
        return jiraId;
    }

    public String getName() {
        return name;
    }


}
