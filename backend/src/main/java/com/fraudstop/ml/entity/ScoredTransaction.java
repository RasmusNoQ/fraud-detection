package com.fraudstop.ml.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "scored_transactions", indexes = {
        @Index(name = "idx_st_state", columnList = "state"),
        @Index(name = "idx_st_timestamp", columnList = "transaction_timestamp"),
        @Index(name = "idx_st_predicted_fraud", columnList = "predicted_fraud")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoredTransaction {

    @Id
    private String transactionId;

    @Column(name = "transaction_timestamp", nullable = false)
    private Instant timestamp;

    private double amount;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private String channel;

    @Column(nullable = false)
    private String transactionType;

    private int customerAge;
    private int accountTenureMonths;
    private boolean isNewBeneficiary;
    private boolean deviceChangeFlag;
    private boolean isNightTransaction;

    // --- Model output ---
    @Column(nullable = false)
    private double fraudProbability;

    @Column(nullable = false)
    private boolean predictedFraud;

    // --- Rule engine output (see RuleEngineService) ---
    private boolean ruleFlagged;

    @Column(length = 500)
    private String ruleHitsCsv; // comma-separated rule IDs that fired, for readability in the DB

    @Column(nullable = false)
    private boolean finalReviewFlag; // predictedFraud OR ruleFlagged - what actually drives notifications/dashboard

    @Column(length = 1000)
    private String topReasonsJson; // SHAP reasons, stored as JSON text for the dashboard's case-file view

    @Column(nullable = false)
    private Instant scoredAt;
}
