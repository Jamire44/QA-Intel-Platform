package com.qip.backend.team.service;

import com.qip.backend.team.DTOs.ProjectDto;
import com.qip.backend.team.entity.Project;
import com.qip.backend.team.entity.Team;
import com.qip.backend.team.repository.ProjectRepository;
import com.qip.backend.team.repository.TeamRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProjectService {


    private final TeamRepository teamRepository;
    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository, TeamRepository teamRepository) {
        this.projectRepository = projectRepository;
        this.teamRepository = teamRepository;
    }

    @Transactional
    public ProjectDto addProject(Long teamId, String jiraId, String name){

        Team team = teamRepository.findById(teamId).orElseThrow(NoSuchElementException::new);

        Project project = new Project(team, jiraId, name);

        Project addedProject = projectRepository.save(project);

        return toProjectDto(addedProject);

    }



    public List<ProjectDto> getAllProjects(){
        List<Project> projects = projectRepository.findAll();
        return projects
                .stream()
                .map(this::toProjectDto)
                .toList();
    }




    public ProjectDto getProjectById(Long projectId){
        Project project = projectRepository.findById(projectId)
                .orElseThrow(NoSuchElementException::new);
        return toProjectDto(project);
    }

    public void removeProjectById(Long id){
        Project project = projectRepository.findById(id)
                .orElseThrow(NoSuchElementException::new);

        projectRepository.delete(project);
    }



    private ProjectDto toProjectDto(Project project){
        return new ProjectDto(
                project.getId(),
                project.getTeam().getId(),
                project.getJiraId(),
                project.getName()
        );
    }

}