package com.qip.backend.team.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "release")
public class Release {

    protected Release() {}

    public Release(String jiraId, String name, LocalDate plannedReleaseDate, Boolean isReleased, Project project) {

        if (jiraId == null || jiraId.isBlank())
            throw new IllegalArgumentException("Jira ID can not be blank");

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name can not be blank");

        if (project == null)
            throw new IllegalArgumentException("Project can not be null");

        if (isReleased == null)
            throw new IllegalArgumentException("isReleased can not be null");


        this.jiraId = jiraId;
        this.name = name;
        this.plannedReleaseDate = plannedReleaseDate;
        this.isReleased = isReleased;
        this.project = project;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "jira_id", nullable = false)
    private String jiraId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "planned_release_date")
    private LocalDate plannedReleaseDate;

    @Column(name = "released", nullable = false)
    private Boolean isReleased;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    public Long getId() {
        return id;
    }

    public String getJiraId() {
        return jiraId;
    }

    public String getName() {
        return name;
    }

    public LocalDate getPlannedReleaseDate() {
        return plannedReleaseDate;
    }

    public boolean isReleased() {
        return isReleased;
    }

    public Project getProject() {
        return project;
    }

    public void update(String name, LocalDate plannedReleaseDate, boolean isReleased){
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name can not be blank");

        this.name = name;
        this.plannedReleaseDate = plannedReleaseDate;
        this.isReleased = isReleased;
    }
}
