package com.pfm.backend.analytics.web.dto;

import java.util.List;

public record DailyStatsResponse(
        String date,
        String incomeTotal,
        String expenseTotal,
        String netCashflow,
        List<CategoryAmount> topCategories
) {
    public record CategoryAmount(String category, String amount) {}
}
