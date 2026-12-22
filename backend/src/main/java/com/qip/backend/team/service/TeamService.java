package com.qip.backend.team.service;

import com.qip.backend.team.DTOs.TeamDto;
import com.qip.backend.team.entity.Team;
import com.qip.backend.team.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TeamService {

    private final TeamRepository teamRepository;

    public TeamService(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    public TeamDto addTeam(String jiraId, String name){
        Team team = new Team(jiraId, name);
        Team addedTeam = teamRepository.save(team);
        return toTeamDto(addedTeam);
    }

    public List<TeamDto> getAllTeams(){
        List<Team> teams = teamRepository.findAll();
        return teams
                .stream()
                .map(this::toTeamDto)
                .toList();
    }

    public TeamDto findTeamById(Long teamId){
        Team team = teamRepository.findById(teamId)
                .orElseThrow(NoSuchElementException::new);
        return toTeamDto(team);
    }

    public void removeTeamById(Long id){
        Team team = teamRepository.findById(id)
                .orElseThrow(NoSuchElementException::new);

        teamRepository.delete(team);
    }

    private TeamDto toTeamDto(Team team){
        return new TeamDto(
                team.getId(),
                team.getJiraId(),
                team.getName()
        );

    }
}