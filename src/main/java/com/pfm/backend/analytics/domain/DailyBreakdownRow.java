package com.pfm.backend.analytics.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DailyBreakdownRow {
    private LocalDate entryDate;
    private BigDecimal income;
    private BigDecimal expense;

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    public BigDecimal getIncome() {
        return income;
    }

    public void setIncome(BigDecimal income) {
        this.income = income;
    }

    public BigDecimal getExpense() {
        return expense;
    }

    public void setExpense(BigDecimal expense) {
        this.expense = expense;
    }
}
