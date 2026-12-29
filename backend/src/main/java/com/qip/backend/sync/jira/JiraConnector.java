package com.qip.backend.sync.jira;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class JiraConnector {

    private static final String BASE_URL = "https://api.atlassian.com/ex/jira";

    private final RestClient restClient;

    public JiraConnector(RestClient.Builder builder, @Value("${jira.api-key}") String apiKey, @Value("${jira.cloud-id}") String cloudId, @Value("${jira.email}") String email) {
        this.restClient = builder
                .baseUrl(BASE_URL + "/" + cloudId + "/rest/api/3/project")
                .defaultHeaders(headers -> headers.setBasicAuth(email, apiKey))
                .build();
    }

    // "https://api.atlassian.com/ex/jira/54f00b3e-d4fc-4ec5-bcdc-1ee4a3c3e297/rest/api/3/project/PAY/versions"


    public List<JiraReleaseDto> getReleasesForProject(String projectCode){
        List<JiraReleaseDto> jiraReleaseDtos = restClient.get()
                .uri("/{projectCode}/versions", projectCode)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<List<JiraReleaseDto>>(){});

        return jiraReleaseDtos;
    }
}
