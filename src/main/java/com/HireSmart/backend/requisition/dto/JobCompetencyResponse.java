package com.HireSmart.backend.requisition.dto;

import com.HireSmart.backend.requisition.enums.CompetencyType;

public record JobCompetencyResponse(
        Long id,
        CompetencyType competencyType,
        Integer weight,
        Integer minimumScore
) {}
