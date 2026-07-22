package com.fraudstop.ml.service;

import com.fraudstop.ml.dto.DashboardSummaryResponse;
import com.fraudstop.ml.entity.ScoredTransaction;
import com.fraudstop.ml.repository.ScoredTransactionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * This is the "DB script" that pulls aggregate metrics for the dashboard -
 * implemented as native SQL queries in ScoredTransactionRepository, run
 * on-demand per request. At the row counts this table will realistically
 * hit, that's fast enough; if it ever isn't, the next step is a
 * materialized view refreshed on a schedule (@Scheduled, same pattern as
 * the simulator) rather than changing this service's shape.
 */
@Service
public class DashboardMetricsService {

    private final ScoredTransactionRepository repository;

    public DashboardMetricsService(ScoredTransactionRepository repository) {
        this.repository = repository;
    }

    public DashboardSummaryResponse getSummary() {
        List<Object[]> headline = repository.findHeadlineMetrics();
        Object[] h = headline.isEmpty() ? new Object[]{0L, 0L, 0L, 0.0, 0.0} : headline.get(0);

        long totalTransactions = toLong(h[0]);
        long predictedFraudCount = toLong(h[1]);
        long reviewQueueCount = toLong(h[2]);
        double avgFraudProbability = h[3] != null ? ((Number) h[3]).doubleValue() : 0.0;
        double fraudRatePct = h[4] != null ? ((Number) h[4]).doubleValue() : 0.0;

        List<DashboardSummaryResponse.StateBreakdown> topStates = repository.findTop5FraudulentStates().stream()
                .map(r -> new DashboardSummaryResponse.StateBreakdown(
                        (String) r[0], toLong(r[1]), toLong(r[2]), ((Number) r[3]).doubleValue()))
                .toList();

        List<DashboardSummaryResponse.ChannelBreakdown> channels = repository.findFraudByChannel().stream()
                .map(r -> new DashboardSummaryResponse.ChannelBreakdown(
                        (String) r[0], toLong(r[1]), toLong(r[2]), ((Number) r[3]).doubleValue()))
                .toList();

        List<DashboardSummaryResponse.TrendPoint> trend = repository.findPerMinuteTrend(30).stream()
                .map(r -> new DashboardSummaryResponse.TrendPoint(
                        String.valueOf(r[0]), toLong(r[1]), toLong(r[2])))
                .toList();

        List<DashboardSummaryResponse.AlertSummary> alerts = repository
                .findTop25ByFinalReviewFlagTrueOrderByTimestampDesc().stream()
                .map(this::toAlertSummary)
                .toList();

        return new DashboardSummaryResponse(
                totalTransactions, predictedFraudCount, reviewQueueCount,
                avgFraudProbability, fraudRatePct, topStates, channels, trend, alerts
        );
    }

    public List<ScoredTransaction> getRecentTransactions(int limit) {
        return repository.findAllByOrderByTimestampDesc(PageRequest.of(0, limit));
    }

    private DashboardSummaryResponse.AlertSummary toAlertSummary(ScoredTransaction tx) {
        return new DashboardSummaryResponse.AlertSummary(
                tx.getTransactionId(), tx.getState(), tx.getChannel(), tx.getAmount(),
                tx.getFraudProbability(), tx.getRuleHitsCsv()
        );
    }

    private long toLong(Object o) {
        return o == null ? 0L : ((Number) o).longValue();
    }
}
