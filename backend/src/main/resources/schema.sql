-- schema.sql
-- ------------------------------------------------------------------
-- Explicit table definition matching ScoredTransaction.java exactly.
-- Column names follow Hibernate's default camelCase -> snake_case
-- conversion, so these match what ddl-auto=update would generate
-- anyway - this makes it explicit and repeatable instead of implicit
-- and silent.

CREATE TABLE IF NOT EXISTS scored_transactions (
    transaction_id           VARCHAR(255) PRIMARY KEY,
    transaction_timestamp    TIMESTAMP NOT NULL,
    amount                   DOUBLE PRECISION NOT NULL,
    state                    VARCHAR(255) NOT NULL,
    channel                  VARCHAR(255) NOT NULL,
    transaction_type         VARCHAR(255) NOT NULL,
    customer_age              INTEGER NOT NULL,
    account_tenure_months     INTEGER NOT NULL,
    is_new_beneficiary         BOOLEAN NOT NULL,
    device_change_flag         BOOLEAN NOT NULL,
    is_night_transaction        BOOLEAN NOT NULL,

    fraud_probability          DOUBLE PRECISION NOT NULL,
    predicted_fraud             BOOLEAN NOT NULL,

    rule_flagged                 BOOLEAN NOT NULL DEFAULT FALSE,
    rule_hits_csv                 VARCHAR(500),

    final_review_flag              BOOLEAN NOT NULL,
    top_reasons_json                VARCHAR(1000),

    scored_at                        TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_st_state ON scored_transactions (state);
CREATE INDEX IF NOT EXISTS idx_st_timestamp ON scored_transactions (transaction_timestamp);
CREATE INDEX IF NOT EXISTS idx_st_predicted_fraud ON scored_transactions (predicted_fraud);