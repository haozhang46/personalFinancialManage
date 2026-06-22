package com.pfm.backend.agent.service;

import com.pfm.backend.agent.web.dto.AgentContextResponse;
import com.pfm.backend.analytics.domain.CategoryTotal;
import com.pfm.backend.analytics.service.AnalyticsService;
import com.pfm.backend.analytics.web.dto.DailyStatsResponse;
import com.pfm.backend.budget.service.BudgetService;
import com.pfm.backend.budget.web.dto.BudgetStatusResponse;
import com.pfm.backend.debt.service.DebtService;
import com.pfm.backend.debt.web.dto.DebtResponse;
import com.pfm.backend.ledger.mapper.LedgerEntryMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AgentContextService {
    private final AnalyticsService analyticsService;
    private final BudgetService budgetService;
    private final DebtService debtService;
    private final LedgerEntryMapper ledgerEntryMapper;

    public AgentContextService(
            AnalyticsService analyticsService,
            BudgetService budgetService,
            DebtService debtService,
            LedgerEntryMapper ledgerEntryMapper) {
        this.analyticsService = analyticsService;
        this.budgetService = budgetService;
        this.debtService = debtService;
        this.ledgerEntryMapper = ledgerEntryMapper;
    }

    public AgentContextResponse build(Long userId, LocalDate startDate, LocalDate endDate) {
        List<AgentContextResponse.DailySnapshot> dailySnapshots = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            DailyStatsResponse stats = analyticsService.getDailyStats(userId, date);
            dailySnapshots.add(new AgentContextResponse.DailySnapshot(
                    stats.date(),
                    stats.incomeTotal(),
                    stats.expenseTotal(),
                    stats.topCategories().stream()
                            .map(c -> new AgentContextResponse.DailySnapshot.CategoryAmount(c.category(), c.amount()))
                            .toList()));
        }

        String yearMonth = YearMonth.from(endDate).toString();
        BudgetStatusResponse budgetStatus = budgetService.status(userId, yearMonth);
        AgentContextResponse.BudgetStatus budgetSummary = toBudgetSummary(budgetStatus);

        List<AgentContextResponse.DebtSummary> debts = debtService.list(userId).stream()
                .map(this::toDebtSummary)
                .toList();

        List<String> highlights = buildHighlights(userId, startDate, endDate, budgetStatus);

        return new AgentContextResponse(
                new AgentContextResponse.Period(startDate.toString(), endDate.toString()),
                highlights,
                dailySnapshots,
                budgetSummary,
                debts);
    }

    private AgentContextResponse.BudgetStatus toBudgetSummary(BudgetStatusResponse budgetStatus) {
        BigDecimal totalBudget = new BigDecimal(budgetStatus.totalBudget());
        BigDecimal totalSpent = new BigDecimal(budgetStatus.totalActual());
        BigDecimal remaining = totalBudget.subtract(totalSpent);
        return new AgentContextResponse.BudgetStatus(
                budgetStatus.totalBudget(),
                budgetStatus.totalActual(),
                remaining.toPlainString());
    }

    private AgentContextResponse.DebtSummary toDebtSummary(DebtResponse debt) {
        return new AgentContextResponse.DebtSummary(
                debt.name(), debt.remainingPrincipal(), debt.installment());
    }

    private List<String> buildHighlights(
            Long userId, LocalDate startDate, LocalDate endDate, BudgetStatusResponse budgetStatus) {
        List<String> highlights = new ArrayList<>();

        List<CategoryTotal> topCategories =
                ledgerEntryMapper.sumExpenseByCategoryForDateRange(userId, startDate, endDate);
        if (!topCategories.isEmpty()) {
            CategoryTotal top = topCategories.getFirst();
            highlights.add("Top spending category: " + top.getCategory() + " (" + top.getAmount().toPlainString() + ")");
        }

        BigDecimal totalBudget = new BigDecimal(budgetStatus.totalBudget());
        BigDecimal totalSpent = new BigDecimal(budgetStatus.totalActual());
        if (totalBudget.compareTo(BigDecimal.ZERO) > 0 && totalSpent.compareTo(totalBudget) > 0) {
            highlights.add("Budget overrun: spent " + totalSpent.toPlainString() + " of " + totalBudget.toPlainString());
        }

        BigDecimal income = ledgerEntryMapper.sumByUserIdAndDateRangeAndType(userId, startDate, endDate, "INCOME");
        BigDecimal expense = ledgerEntryMapper.sumByUserIdAndDateRangeAndType(userId, startDate, endDate, "EXPENSE");
        highlights.add("Net cashflow: " + income.subtract(expense).toPlainString());

        return highlights;
    }
}
