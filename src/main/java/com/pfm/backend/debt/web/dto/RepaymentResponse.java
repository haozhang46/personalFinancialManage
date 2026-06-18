package com.pfm.backend.debt.web.dto;

public record RepaymentResponse(Long id, String amount, String paymentDate, String note, String createdAt) {}
