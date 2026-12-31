package com.qip.backend.sync;

import com.qip.backend.sync.jira.JiraConnector;
import com.qip.backend.sync.jira.JiraReleaseDto;
import com.qip.backend.sync.jira.JiraSyncService;
import com.qip.backend.team.service.ReleaseService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class JiraSyncServiceTest {

    LocalDate time = LocalDate.now();

    @Test
    void connectorReturnsFourReleases() {

        JiraConnector jiraConnector = mock(JiraConnector.class);
        ReleaseService releaseService = mock(ReleaseService.class);

        JiraSyncService jiraSyncService = new JiraSyncService(jiraConnector, releaseService);

        JiraReleaseDto releaseOne = new JiraReleaseDto("4040", "Release 1.0", LocalDate.of(2027, 1, 15), false, "5678");
        JiraReleaseDto releaseTwo = new JiraReleaseDto("4041", "Release 1.1", LocalDate.of(2027, 2, 15), false, "5678");

        when(jiraConnector.getReleasesForProject("5678"))
                .thenReturn(List.of(releaseOne, releaseTwo));

        jiraSyncService.syncReleasesForProject("5678");

        verify(jiraConnector).getReleasesForProject("5678");

        verify(releaseService).upsertRelease(releaseOne);
        verify(releaseService).upsertRelease(releaseTwo);

        verifyNoMoreInteractions(releaseService);

    }

    @Test
    void connectorEmptyRelease(){

        JiraConnector jiraConnector = mock(JiraConnector.class);
        ReleaseService releaseService = mock(ReleaseService.class);

        JiraSyncService jiraSyncService = new JiraSyncService(jiraConnector, releaseService);

        when(jiraConnector.getReleasesForProject("5678"))
                .thenReturn(List.of());

        jiraSyncService.syncReleasesForProject("5678");

        verify(jiraConnector).getReleasesForProject("5678");
        verifyNoInteractions(releaseService);
    }

    @Test
    void syncReleasesFailsWhenConnectorFails(){
        JiraConnector jiraConnector = mock(JiraConnector.class);
        ReleaseService releaseService = mock(ReleaseService.class);

        JiraSyncService jiraSyncService = new JiraSyncService(jiraConnector, releaseService);

        when(jiraConnector.getReleasesForProject("5678"))
                .thenThrow(new RuntimeException("Jira unavailable"));

        assertThrows(RuntimeException.class,
                () -> jiraSyncService.syncReleasesForProject("5678"));

        verify(jiraConnector).getReleasesForProject("5678");
        verifyNoInteractions(releaseService);

    }

}
