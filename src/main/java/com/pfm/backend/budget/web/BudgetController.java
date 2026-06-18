package com.pfm.backend.budget.web;

import com.pfm.backend.budget.service.BudgetService;
import com.pfm.backend.budget.web.dto.*;
import com.pfm.backend.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "Budgets")
@RestController
@RequestMapping("/api/budgets")
public class BudgetController {
    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @Operation(summary = "Set or update a monthly budget for a category")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetResponse set(@CurrentUser Long userId,
                              @Valid @RequestBody BudgetRequest req) {
        return budgetService.set(userId, req);
    }

    @Operation(summary = "List budgets for a given month")
    @GetMapping
    public List<BudgetResponse> list(@CurrentUser Long userId,
                                     @RequestParam String yearMonth) {
        return budgetService.list(userId, yearMonth);
    }

    @Operation(summary = "Get budget vs. actual spending status for a month")
    @GetMapping("/status")
    public BudgetStatusResponse status(@CurrentUser Long userId,
                                       @RequestParam String yearMonth) {
        return budgetService.status(userId, yearMonth);
    }
}
