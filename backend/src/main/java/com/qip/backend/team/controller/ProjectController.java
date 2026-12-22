package com.qip.backend.team.controller;

import com.qip.backend.team.DTOs.CreateProjectRequest;
import com.qip.backend.team.DTOs.ProjectDto;
import com.qip.backend.team.service.ProjectService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/project/")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }



    public ProjectDto addProject(@RequestBody CreateProjectRequest project){

        return projectService.addProject(
                project.teamId(),
                project.jiraId(),
                project.name()
        );
    }


    @GetMapping
    public List<ProjectDto> getAllProjects(){
        return projectService.getAllProjects();
    }


    @GetMapping("{id}")
    public ProjectDto getProjectById(@RequestParam Long id){
        return projectService.getProjectById(id);
    }


    @DeleteMapping("{id}")
    public void removeProjectById(@PathVariable Long id){
        projectService.removeProjectById(id);
    }
}