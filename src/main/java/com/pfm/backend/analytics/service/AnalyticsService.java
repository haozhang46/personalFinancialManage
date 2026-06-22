package com.pfm.backend.analytics.service;

import com.pfm.backend.analytics.domain.CategoryTotal;
import com.pfm.backend.analytics.domain.DailyBreakdownRow;
import com.pfm.backend.analytics.web.dto.DailyStatsResponse;
import com.pfm.backend.analytics.web.dto.MonthlyStatsResponse;
import com.pfm.backend.ledger.mapper.LedgerEntryMapper;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class AnalyticsService {
    private final LedgerEntryMapper ledgerEntryMapper;

    public AnalyticsService(LedgerEntryMapper ledgerEntryMapper) {
        this.ledgerEntryMapper = ledgerEntryMapper;
    }

    public DailyStatsResponse getDailyStats(Long userId, LocalDate date) {
        BigDecimal income = ledgerEntryMapper.sumByUserIdAndDateAndType(userId, date, "INCOME");
        BigDecimal expense = ledgerEntryMapper.sumByUserIdAndDateAndType(userId, date, "EXPENSE");
        List<DailyStatsResponse.CategoryAmount> topCategories = toCategoryAmounts(
                ledgerEntryMapper.sumExpenseByCategoryForDate(userId, date));
        return new DailyStatsResponse(
                date.toString(),
                income.toPlainString(),
                expense.toPlainString(),
                income.subtract(expense).toPlainString(),
                topCategories);
    }

    public MonthlyStatsResponse getMonthlyStats(Long userId, String yearMonth) {
        YearMonth month = YearMonth.parse(yearMonth);
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();
        BigDecimal income = ledgerEntryMapper.sumByUserIdAndDateRangeAndType(
                userId, startDate, endDate, "INCOME");
        BigDecimal expense = ledgerEntryMapper.sumByUserIdAndDateRangeAndType(
                userId, startDate, endDate, "EXPENSE");
        List<DailyStatsResponse.CategoryAmount> topCategories = toCategoryAmounts(
                ledgerEntryMapper.sumExpenseByCategoryForDateRange(userId, startDate, endDate));
        List<MonthlyStatsResponse.DailyBreakdown> dailyBreakdown = ledgerEntryMapper
                .dailyBreakdownByDateRange(userId, startDate, endDate)
                .stream()
                .map(this::toDailyBreakdown)
                .toList();
        return new MonthlyStatsResponse(
                yearMonth,
                income.toPlainString(),
                expense.toPlainString(),
                income.subtract(expense).toPlainString(),
                topCategories,
                dailyBreakdown);
    }

    private List<DailyStatsResponse.CategoryAmount> toCategoryAmounts(List<CategoryTotal> totals) {
        return totals.stream()
                .map(c -> new DailyStatsResponse.CategoryAmount(c.getCategory(), c.getAmount().toPlainString()))
                .toList();
    }

    private MonthlyStatsResponse.DailyBreakdown toDailyBreakdown(DailyBreakdownRow row) {
        return new MonthlyStatsResponse.DailyBreakdown(
                row.getEntryDate().toString(),
                row.getIncome().toPlainString(),
                row.getExpense().toPlainString());
    }
}
