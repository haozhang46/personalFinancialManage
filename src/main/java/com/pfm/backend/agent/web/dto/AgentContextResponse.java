package com.pfm.backend.agent.web.dto;

import java.util.List;
import java.util.Map;

public record AgentContextResponse(
        Period period,
        List<String> highlights,
        List<DailySnapshot> dailySnapshots,
        BudgetStatus budgetStatus,
        List<DebtSummary> debts
) {
    public record Period(String startDate, String endDate) {}

    public record DailySnapshot(
            String date,
            String incomeTotal,
            String expenseTotal,
            List<CategoryAmount> topCategories
    ) {
        public record CategoryAmount(String category, String amount) {}
    }

    public record BudgetStatus(String totalBudget, String totalSpent, String remaining) {}

    public record DebtSummary(String name, String remainingPrincipal, String monthlyPayment) {}
}
