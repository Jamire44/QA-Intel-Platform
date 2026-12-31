package com.qip.backend.sync.jira;

import com.qip.backend.team.DTOs.ProjectDto;
import com.qip.backend.team.DTOs.ReleaseDto;
import com.qip.backend.team.entity.Project;
import com.qip.backend.team.entity.Release;
import com.qip.backend.team.service.ProjectService;
import com.qip.backend.team.service.ReleaseService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JiraSyncService {

    private final JiraConnector jiraConnector;
    private final ReleaseService releaseService;

    public JiraSyncService(JiraConnector jiraConnector, ReleaseService releaseService) {
        this.jiraConnector = jiraConnector;
        this.releaseService = releaseService;
    }

    public void syncReleasesForProject(String projectCode){
        List<JiraReleaseDto> releases = jiraConnector.getReleasesForProject(projectCode);
        System.out.println(releases);
        for (JiraReleaseDto release : releases) {
            releaseService.upsertRelease(release);
        }
    }
}
