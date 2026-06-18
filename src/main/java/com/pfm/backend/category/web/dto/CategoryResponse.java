package com.pfm.backend.category.web.dto;

public record CategoryResponse(Long id, String name, String type, String icon, int sortOrder) {}
