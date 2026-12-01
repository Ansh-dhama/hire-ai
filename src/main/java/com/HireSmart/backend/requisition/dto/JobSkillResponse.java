package com.HireSmart.backend.requisition.dto;

import com.HireSmart.backend.requisition.enums.SkillImportance;
import com.HireSmart.backend.requisition.enums.SkillLevel;

public record JobSkillResponse(
        Long id,
        String skill,
        SkillImportance importance,
        boolean mustHave,
        SkillLevel minimumLevel
) {}
