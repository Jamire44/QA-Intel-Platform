package com.qip.backend.team.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "project")
public class Project {

    protected Project() {}

    public Project(Team team, String jiraId, String name) {

        if (team == null)
            throw new IllegalArgumentException("Team can not be null");

        if (jiraId == null || jiraId.isBlank())
            throw new IllegalArgumentException("Jira ID Can not be blank");

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name can not be blank");

        this.team = team;
        this.jiraId = jiraId;
        this.name = name;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Column(name = "jira_id")
    private String jiraId;

    @Column(name = "name", nullable = false)
    private String name;


    public Long getId() {
        return id;
    }

    public Team getTeam() {
        return team;
    }

    public String getJiraId() {
        return jiraId;
    }

    public String getName() {
        return name;
    }
}
