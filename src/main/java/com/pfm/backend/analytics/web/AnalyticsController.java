package com.pfm.backend.analytics.web;

import com.pfm.backend.analytics.service.AnalyticsService;
import com.pfm.backend.analytics.web.dto.DailyStatsResponse;
import com.pfm.backend.analytics.web.dto.MonthlyStatsResponse;
import com.pfm.backend.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;

@Tag(name = "Analytics")
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Operation(summary = "Get daily income and expense statistics")
    @GetMapping("/daily")
    public DailyStatsResponse daily(@CurrentUser Long userId, @RequestParam LocalDate date) {
        return analyticsService.getDailyStats(userId, date);
    }

    @Operation(summary = "Get monthly income and expense statistics with daily breakdown")
    @GetMapping("/monthly")
    public MonthlyStatsResponse monthly(@CurrentUser Long userId, @RequestParam String yearMonth) {
        return analyticsService.getMonthlyStats(userId, yearMonth);
    }
}
