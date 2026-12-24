package com.qip.backend.team.controller;

import com.qip.backend.team.DTOs.CreateReleaseRequest;
import com.qip.backend.team.DTOs.ReleaseDto;
import com.qip.backend.team.DTOs.UpdateReleaseRequest;
import com.qip.backend.team.service.ReleaseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/release")
public class ReleaseController {

    private final ReleaseService releaseService;

    public ReleaseController(ReleaseService releaseService) {
        this.releaseService = releaseService;
    }

    @PostMapping
    public ReleaseDto createRelease(@RequestBody CreateReleaseRequest releaseRequest){
        return releaseService.createRelease(releaseRequest.jiraId(), releaseRequest.name(), releaseRequest.plannedReleaseDate(), releaseRequest.isReleased(), releaseRequest.projectId());
    }

    @GetMapping
    public List<ReleaseDto> getAllReleases(){
        return releaseService.getAllReleases();
    }

    @GetMapping("/{id}")
    public ReleaseDto getReleaseById(@PathVariable Long id){
        return releaseService.getReleaseById(id);
    }

    @PutMapping("/{releaseId}")
    public ReleaseDto updateRelease(@PathVariable Long releaseId, @RequestBody UpdateReleaseRequest updateReleaseRequest){
        return releaseService.updateRelease(releaseId, updateReleaseRequest);
    }

    @GetMapping("/project/{projectId}")
    public List<ReleaseDto> getReleasesBelongingToProjectById(@PathVariable Long projectId){
        return releaseService.getReleasesBelongingToProjectById(projectId);
    }

    @GetMapping("/jira/{jiraId}")
    public ReleaseDto findReleaseByJiraId(@PathVariable String jiraId){
        return releaseService.findReleaseByJiraId(jiraId);
    }

}
