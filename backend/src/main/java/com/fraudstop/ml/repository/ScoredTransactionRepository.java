package com.fraudstop.ml.repository;

import com.fraudstop.ml.entity.ScoredTransaction;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ScoredTransactionRepository extends JpaRepository<ScoredTransaction, String> {

    long countByFinalReviewFlagTrue();

    List<ScoredTransaction> findTop25ByFinalReviewFlagTrueOrderByTimestampDesc();

    List<ScoredTransaction> findAllByOrderByTimestampDesc(Pageable pageable);

    // --- "Top 5 fraudulent states" - the aggregate query the dashboard's headline chart runs ---
    @Query(value = """
        SELECT state,
               COUNT(*) AS transaction_count,
               SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END) AS flagged_count,
               ROUND(100.0 * SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END) / COUNT(*), 2) AS fraud_rate_pct
        FROM scored_transactions
        GROUP BY state
        ORDER BY flagged_count DESC
        LIMIT 5
        """, nativeQuery = true)
    List<Object[]> findTop5FraudulentStates();

    // --- Channel breakdown ---
    @Query(value = """
        SELECT channel,
               COUNT(*) AS transaction_count,
               SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END) AS flagged_count,
               ROUND(100.0 * SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END) / COUNT(*), 2) AS fraud_rate_pct
        FROM scored_transactions
        GROUP BY channel
        ORDER BY flagged_count DESC
        """, nativeQuery = true)
    List<Object[]> findFraudByChannel();

    // --- Headline KPIs in one round trip ---
    @Query(value = """
        SELECT COUNT(*) AS total_transactions,
               SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END) AS predicted_fraud_count,
               SUM(CASE WHEN final_review_flag THEN 1 ELSE 0 END) AS review_queue_count,
               ROUND(AVG(fraud_probability)::numeric, 4) AS avg_fraud_probability,
               ROUND(100.0 * SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END) / NULLIF(COUNT(*), 0), 3) AS fraud_rate_pct
        FROM scored_transactions
        """, nativeQuery = true)
    List<Object[]> findHeadlineMetrics();

    // --- Trend: transactions + fraud count per minute, for a live sparkline ---
    @Query(value = """
        SELECT date_trunc('minute', transaction_timestamp) AS minute_bucket,
               COUNT(*) AS transaction_count,
               SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END) AS flagged_count
        FROM scored_transactions
        WHERE transaction_timestamp > NOW() - (:lookbackMinutes || ' minutes')::interval
        GROUP BY minute_bucket
        ORDER BY minute_bucket
        """, nativeQuery = true)
    List<Object[]> findPerMinuteTrend(@Param("lookbackMinutes") int lookbackMinutes);
}
