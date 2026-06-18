package com.pfm.backend.debt.web;

import com.pfm.backend.debt.service.DebtService;
import com.pfm.backend.debt.web.dto.*;
import com.pfm.backend.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/debts")
public class DebtController {
    private final DebtService debtService;

    public DebtController(DebtService debtService) {
        this.debtService = debtService;
    }

    @GetMapping
    public List<DebtResponse> list(@CurrentUser Long userId) {
        return debtService.list(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DebtResponse create(@CurrentUser Long userId,
                               @Valid @RequestBody CreateDebtRequest req) {
        return debtService.create(userId, req);
    }

    @PostMapping("/{id}/repayments")
    @ResponseStatus(HttpStatus.CREATED)
    public RepaymentResponse addRepayment(@PathVariable Long id,
                                          @Valid @RequestBody RepaymentRequest req) {
        return debtService.addRepayment(id, req);
    }
}
