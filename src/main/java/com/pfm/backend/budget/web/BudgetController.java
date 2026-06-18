package com.pfm.backend.budget.web;

import com.pfm.backend.budget.service.BudgetService;
import com.pfm.backend.budget.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {
    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetResponse set(@RequestHeader("X-User-Id") Long userId,
                              @Valid @RequestBody BudgetRequest req) {
        return budgetService.set(userId, req);
    }

    @GetMapping
    public List<BudgetResponse> list(@RequestHeader("X-User-Id") Long userId,
                                     @RequestParam String yearMonth) {
        return budgetService.list(userId, yearMonth);
    }

    @GetMapping("/status")
    public BudgetStatusResponse status(@RequestHeader("X-User-Id") Long userId,
                                       @RequestParam String yearMonth) {
        return budgetService.status(userId, yearMonth);
    }
}
