package com.pfm.backend.debt.web.dto;

public record DebtResponse(
        Long id, String type, String name, String principal,
        double interestRate, String installment,
        String startDate, String endDate, String status, String note,
        String remainingPrincipal, String totalRepaid
) {}
