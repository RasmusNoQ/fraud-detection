package com.fraudstop.ml.controller;

import com.fraudstop.ml.dto.TransactionIngestRequest;
import com.fraudstop.ml.entity.ScoredTransaction;
import com.fraudstop.ml.service.DashboardMetricsService;
import com.fraudstop.ml.service.FraudDecisionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final FraudDecisionService fraudDecisionService;
    private final DashboardMetricsService dashboardMetricsService;

    public TransactionController(FraudDecisionService fraudDecisionService,
                                  DashboardMetricsService dashboardMetricsService) {
        this.fraudDecisionService = fraudDecisionService;
        this.dashboardMetricsService = dashboardMetricsService;
    }

    /**
     * The entry point for a transaction: scores it via the model service,
     * applies rules, persists the decision, and fires a notification if
     * flagged. This is what the simulator calls internally, and what a
     * real core-banking integration would call externally.
     */
    @PostMapping("/ingest")
    public ResponseEntity<ScoredTransaction> ingest(@Valid @RequestBody TransactionIngestRequest request) {
        ScoredTransaction result = fraudDecisionService.processTransaction(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<ScoredTransaction>> recent(
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(dashboardMetricsService.getRecentTransactions(limit));
    }
}
