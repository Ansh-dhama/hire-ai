package com.HireSmart.backend.requisition.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateJobRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotBlank String department,
        @NotNull @Min(1) Integer vacancyCount
) {}
