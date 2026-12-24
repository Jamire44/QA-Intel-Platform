package com.qip.backend.team.service;

import com.qip.backend.team.DTOs.ReleaseDto;
import com.qip.backend.team.DTOs.UpdateReleaseRequest;
import com.qip.backend.team.entity.Project;
import com.qip.backend.team.entity.Release;
import com.qip.backend.team.repository.ProjectRepository;
import com.qip.backend.team.repository.ReleaseRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ReleaseService {

    private final ReleaseRepository releaseRepository;
    private final ProjectRepository projectRepository;

    public ReleaseService(ReleaseRepository releaseRepository, ProjectRepository projectRepository) {
        this.releaseRepository = releaseRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public ReleaseDto createRelease(String jiraId, String name, LocalDate plannedReleaseDate, boolean isRelease, Long projectId){

        Project project = projectRepository.findById(projectId)
                .orElseThrow(NoSuchElementException::new);

        Release release = new Release(jiraId, name, plannedReleaseDate, isRelease, project);

        Release savedRelease = releaseRepository.save(release);

        return toReleaseDto(savedRelease);
    }

    public List<ReleaseDto> getAllReleases(){
        List<Release> releases = releaseRepository.findAll();
        return releases.stream()
                .map(this::toReleaseDto)
                .toList();
    }

    public ReleaseDto getReleaseById(Long id){
        Release release = releaseRepository.findById(id)
                .orElseThrow(NoSuchElementException::new);

        return toReleaseDto(release);
    }

    @Transactional
    public ReleaseDto updateRelease(Long releaseId, UpdateReleaseRequest updatedRelease){
        Release foundRelease = releaseRepository.findById(releaseId)
                .orElseThrow(NoSuchElementException::new);

        foundRelease.update(updatedRelease.name(), updatedRelease.plannedReleaseDate(), updatedRelease.isReleased());

        return toReleaseDto(foundRelease);
    }

    public List<ReleaseDto> getReleasesBelongingToProjectById(Long projectId){
        List<Release> releases = releaseRepository.findAllByProject_id(projectId);
        return releases.stream().map(this::toReleaseDto).toList();
    }

    public ReleaseDto findReleaseByJiraId(String jiraId){
        Release release = releaseRepository.findByJiraId(jiraId)
                .orElseThrow(NoSuchElementException::new);

        return toReleaseDto(release);
    }

    private ReleaseDto toReleaseDto(Release release){
        return new ReleaseDto(
          release.getId(),
          release.getJiraId(),
          release.getName(),
          release.getPlannedReleaseDate(),
          release.isReleased(),
          release.getProject().getId()
        );
    }

}
