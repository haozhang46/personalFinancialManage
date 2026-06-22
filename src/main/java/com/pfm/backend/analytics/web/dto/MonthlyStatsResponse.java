package com.pfm.backend.analytics.web.dto;

import java.util.List;

public record MonthlyStatsResponse(
        String yearMonth,
        String incomeTotal,
        String expenseTotal,
        String netCashflow,
        List<DailyStatsResponse.CategoryAmount> topCategories,
        List<DailyBreakdown> dailyBreakdown
) {
    public record DailyBreakdown(String date, String income, String expense) {}
}
