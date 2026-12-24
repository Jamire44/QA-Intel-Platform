package com.qip.backend.team.DTOs;

import java.time.LocalDate;

public record UpdateReleaseRequest(

        String name,
        LocalDate plannedReleaseDate,
        boolean isReleased

){}
