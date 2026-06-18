package com.pfm.backend.budget.service;

import com.pfm.backend.budget.domain.Budget;
import com.pfm.backend.budget.mapper.BudgetMapper;
import com.pfm.backend.budget.web.dto.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class BudgetService {
    private final BudgetMapper budgetMapper;

    public BudgetService(BudgetMapper budgetMapper) {
        this.budgetMapper = budgetMapper;
    }

    public BudgetResponse set(Long userId, BudgetRequest req) {
        Budget b = new Budget();
        b.setUserId(userId);
        b.setYearMonth(req.yearMonth());
        b.setCategory(req.category());
        b.setAmount(new BigDecimal(req.amount()));
        budgetMapper.insert(b);
        return new BudgetResponse(b.getId(), b.getYearMonth(), b.getCategory(), b.getAmount().toString());
    }

    public List<BudgetResponse> list(Long userId, String yearMonth) {
        return budgetMapper.findByUserIdAndYearMonth(userId, yearMonth)
                .stream().map(b -> new BudgetResponse(b.getId(), b.getYearMonth(), b.getCategory(), b.getAmount().toString()))
                .toList();
    }

    public BudgetStatusResponse status(Long userId, String yearMonth) {
        List<Budget> budgets = budgetMapper.findByUserIdAndYearMonth(userId, yearMonth);
        List<BudgetStatusResponse.BudgetItem> items = new ArrayList<>();
        BigDecimal totalBudget = BigDecimal.ZERO;
        for (Budget b : budgets) {
            BigDecimal actual = budgetMapper.sumExpenseByYearMonthAndCategory(userId, yearMonth, b.getCategory());
            totalBudget = totalBudget.add(b.getAmount());
            BigDecimal pct = b.getAmount().compareTo(BigDecimal.ZERO) > 0
                    ? actual.divide(b.getAmount(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
                    : BigDecimal.ZERO;
            items.add(new BudgetStatusResponse.BudgetItem(b.getCategory(), b.getAmount().toString(), actual.toString(), pct.intValue()));
        }
        BigDecimal totalActual = budgetMapper.sumExpenseByYearMonth(userId, yearMonth);
        return new BudgetStatusResponse(yearMonth, items, totalBudget.toString(), totalActual.toString());
    }
}
