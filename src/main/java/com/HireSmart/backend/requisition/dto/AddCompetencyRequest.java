package com.HireSmart.backend.requisition.dto;

import com.HireSmart.backend.requisition.enums.CompetencyType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddCompetencyRequest(
        @NotNull CompetencyType competencyType,
        @NotNull @Min(1) @Max(100) Integer weight,
        @NotNull @Min(0) @Max(10) Integer minimumScore
) {}
