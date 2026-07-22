-- dashboard_metrics.sql
-- ------------------------------------------------------------------
-- The same queries ScoredTransactionRepository runs via JPA @Query,
-- laid out here so you can run them directly against Postgres for
-- debugging, ad-hoc analysis, or a BI tool - without going through
-- the Java app at all.
--
-- Run with:  psql -h localhost -U fraud_app -d frauddb -f dashboard_metrics.sql

-- 1. Headline KPIs
SELECT
    COUNT(*)                                                              AS total_transactions,
    SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END)                      AS predicted_fraud_count,
    SUM(CASE WHEN final_review_flag THEN 1 ELSE 0 END)                    AS review_queue_count,
    ROUND(AVG(fraud_probability)::numeric, 4)                             AS avg_fraud_probability,
    ROUND(100.0 * SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END)
          / NULLIF(COUNT(*), 0), 3)                                       AS fraud_rate_pct
FROM scored_transactions;

-- 2. Top 5 fraudulent states
SELECT
    state,
    COUNT(*)                                                    AS transaction_count,
    SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END)            AS flagged_count,
    ROUND(100.0 * SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END)
          / COUNT(*), 2)                                        AS fraud_rate_pct
FROM scored_transactions
GROUP BY state
ORDER BY flagged_count DESC
LIMIT 5;

-- 3. Fraud rate by channel
SELECT
    channel,
    COUNT(*)                                                    AS transaction_count,
    SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END)            AS flagged_count,
    ROUND(100.0 * SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END)
          / COUNT(*), 2)                                        AS fraud_rate_pct
FROM scored_transactions
GROUP BY channel
ORDER BY flagged_count DESC;

-- 4. Per-minute trend (last 30 minutes) - what the live sparkline plots
SELECT
    date_trunc('minute', transaction_timestamp)  AS minute_bucket,
    COUNT(*)                                     AS transaction_count,
    SUM(CASE WHEN predicted_fraud THEN 1 ELSE 0 END) AS flagged_count
FROM scored_transactions
WHERE transaction_timestamp > NOW() - INTERVAL '30 minutes'
GROUP BY minute_bucket
ORDER BY minute_bucket;

-- 5. Recent review queue (what feeds the alerts table)
SELECT
    transaction_id, transaction_timestamp, state, channel, transaction_type,
    amount, fraud_probability, rule_hits_csv
FROM scored_transactions
WHERE final_review_flag = true
ORDER BY transaction_timestamp DESC
LIMIT 25;
