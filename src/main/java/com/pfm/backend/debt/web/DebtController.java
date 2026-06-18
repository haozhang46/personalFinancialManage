package com.pfm.backend.debt.web;

import com.pfm.backend.debt.service.DebtService;
import com.pfm.backend.debt.web.dto.*;
import com.pfm.backend.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "Debts")
@RestController
@RequestMapping("/api/debts")
public class DebtController {
    private final DebtService debtService;

    public DebtController(DebtService debtService) {
        this.debtService = debtService;
    }

    @Operation(summary = "List all debts for the current user")
    @GetMapping
    public List<DebtResponse> list(@CurrentUser Long userId) {
        return debtService.list(userId);
    }

    @Operation(summary = "Create a debt record")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DebtResponse create(@CurrentUser Long userId,
                               @Valid @RequestBody CreateDebtRequest req) {
        return debtService.create(userId, req);
    }

    @Operation(summary = "Record a repayment against a debt")
    @PostMapping("/{id}/repayments")
    @ResponseStatus(HttpStatus.CREATED)
    public RepaymentResponse addRepayment(@PathVariable Long id,
                                          @Valid @RequestBody RepaymentRequest req) {
        return debtService.addRepayment(id, req);
    }
}
