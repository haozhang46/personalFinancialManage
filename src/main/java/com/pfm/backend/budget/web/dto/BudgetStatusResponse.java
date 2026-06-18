package com.pfm.backend.budget.web.dto;

import java.util.List;

public record BudgetStatusResponse(
        String yearMonth,
        List<BudgetItem> budgets,
        String totalBudget,
        String totalActual
) {
    public record BudgetItem(String category, String budgetAmount, String actualAmount, int percentage) {}
}
