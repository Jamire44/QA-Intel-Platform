package com.qip.backend.team.repository;

import com.qip.backend.team.entity.Release;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReleaseRepository extends JpaRepository<Release, Long> {

    List<Release> findAllByProjectId(Long projectId);

    Optional<Release> findByJiraId(String jiraId);

    Boolean existsByJiraId(String jiraId);
}
