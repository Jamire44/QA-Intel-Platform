package com.qip.backend.sync.controller;


import com.qip.backend.sync.DTOs.SyncJobDto;
import com.qip.backend.sync.service.SyncJobService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sync")
public class SyncJobController {

    private final SyncJobService syncJobService;

    public SyncJobController(SyncJobService syncJobService) {
        this.syncJobService = syncJobService;
    }


    @GetMapping("/jobs")
    public List<SyncJobDto> findAllSyncJobs(){
        return syncJobService.findAllSyncJobs();
    }

    @PostMapping
    public void startSync(){
        syncJobService.startSyncJob();
    }

}
