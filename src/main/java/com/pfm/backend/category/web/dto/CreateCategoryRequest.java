package com.pfm.backend.category.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryRequest(
        @NotBlank String name,
        @NotBlank String type,
        String icon,
        Integer sortOrder
) {}
