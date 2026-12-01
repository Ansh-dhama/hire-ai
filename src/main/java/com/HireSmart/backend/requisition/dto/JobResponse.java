package com.HireSmart.backend.requisition.dto;

import com.HireSmart.backend.requisition.enums.JobStatus;

import java.time.Instant;
import java.util.List;

public record JobResponse(
        Long id,
        String title,
        String description,
        String department,
        Integer vacancyCount,
        JobStatus status,
        Long createdBy,
        Instant createdAt,
        List<JobSkillResponse> skills,
        List<JobCompetencyResponse> competencies
) {}
