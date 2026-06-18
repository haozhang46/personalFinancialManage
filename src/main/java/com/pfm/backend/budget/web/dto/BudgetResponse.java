package com.pfm.backend.budget.web.dto;

public record BudgetResponse(Long id, String yearMonth, String category, String amount) {}
