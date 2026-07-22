package com.fraudstop.ml.controller;

import com.fraudstop.ml.dto.DashboardSummaryResponse;
import com.fraudstop.ml.service.DashboardMetricsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardMetricsService dashboardMetricsService;

    public DashboardController(DashboardMetricsService dashboardMetricsService) {
        this.dashboardMetricsService = dashboardMetricsService;
    }

    /**
     * The React dashboard polls this endpoint (every few seconds) for a
     * live view: total transactions, fraud count, top 5 fraudulent
     * states, channel breakdown, a per-minute trend, and recent alerts.
     */
    @GetMapping("/summary")
    public DashboardSummaryResponse summary() {
        return dashboardMetricsService.getSummary();
    }
}
