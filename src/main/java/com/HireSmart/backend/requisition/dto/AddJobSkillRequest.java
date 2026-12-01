package com.HireSmart.backend.requisition.dto;

import com.HireSmart.backend.requisition.enums.SkillImportance;
import com.HireSmart.backend.requisition.enums.SkillLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddJobSkillRequest(
        @NotBlank String skill,
        @NotNull SkillImportance importance,
        @NotNull SkillLevel minimumLevel
) {}
