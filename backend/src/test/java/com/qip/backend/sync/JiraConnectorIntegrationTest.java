package com.qip.backend.sync;


import com.qip.backend.sync.jira.JiraConnector;
import com.qip.backend.sync.jira.JiraReleaseDto;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "spring.datasource.url=jdbc:postgresql://localhost:5434/qip_test")
@Transactional
public class JiraConnectorIntegrationTest {

    @Autowired
    JiraConnector jiraConnector;

    @Test
    void testConnectionForJiraForPay(){
        List<JiraReleaseDto> response = jiraConnector.getReleasesForProject("PAY");
        JiraReleaseDto releaseDto = response.get(0);
        assertNotNull(releaseDto);
    }


}
