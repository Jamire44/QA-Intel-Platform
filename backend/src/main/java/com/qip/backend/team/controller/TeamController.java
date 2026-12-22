package com.qip.backend.team.controller;

import com.qip.backend.team.DTOs.CreateTeamRequest;
import com.qip.backend.team.DTOs.TeamDto;
import com.qip.backend.team.service.TeamService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/team/")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    public TeamDto addTeam(@RequestBody CreateTeamRequest team){
        return teamService.addTeam(
                team.jiraId(),
                team.name()
        );
    }


    @GetMapping
    public List<TeamDto> getAllTeam(){
        return teamService.getAllTeams();
    }


    @GetMapping("{id}")
    public TeamDto getTeamById(@PathVariable Long id){
        return teamService.findTeamById(id);
    }


    @DeleteMapping("{id}")
    public void removeTeamById(@PathVariable Long id){
        teamService.removeTeamById(id);
    }
}