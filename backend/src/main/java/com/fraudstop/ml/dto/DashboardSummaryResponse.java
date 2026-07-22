package com.fraudstop.ml.dto;

import java.util.List;

public record DashboardSummaryResponse(
        long totalTransactions,
        long predictedFraudCount,
        long reviewQueueCount,
        double avgFraudProbability,
        double fraudRatePct,
        List<StateBreakdown> top5FraudulentStates,
        List<ChannelBreakdown> channelBreakdown,
        List<TrendPoint> perMinuteTrend,
        List<AlertSummary> recentAlerts
) {
    public record StateBreakdown(String state, long transactionCount, long flaggedCount, double fraudRatePct) {}

    public record ChannelBreakdown(String channel, long transactionCount, long flaggedCount, double fraudRatePct) {}

    public record TrendPoint(String minuteBucket, long transactionCount, long flaggedCount) {}

    public record AlertSummary(String transactionId, String state, String channel, double amount,
                                double fraudProbability, String ruleHits) {}
}
