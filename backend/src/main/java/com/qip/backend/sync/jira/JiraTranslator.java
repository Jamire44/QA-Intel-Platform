package com.qip.backend.sync.jira;

import com.qip.backend.team.entity.Project;
import com.qip.backend.team.entity.Release;
import org.springframework.stereotype.Component;

@Component
public class JiraTranslator {

    public Release translateJiraRelease(JiraReleaseDto jiraReleaseDto, Project project){
        return new Release(
                jiraReleaseDto.jiraId(),
                jiraReleaseDto.name(),
                jiraReleaseDto.plannedReleaseDate(),
                jiraReleaseDto.isReleased(),
                project
        );
    }

}
