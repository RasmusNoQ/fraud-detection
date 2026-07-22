package com.fraudstop.ml.service;

import com.fraudstop.ml.dto.TransactionIngestRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic rules running alongside the ML model - zero inference
 * latency, catches known patterns instantly, and is a safety net for
 * anything the model scores low on. Mirrors src/rule_engine.py from the
 * batch pipeline so both layers agree on what "suspicious" looks like.
 */
@Service
public class RuleEngineService {

    public record RuleResult(List<String> hitRuleIds, boolean flagged) {}

    public RuleResult evaluate(TransactionIngestRequest tx) {
        List<String> hits = new ArrayList<>();

        if (tx.isNewBeneficiary() && "Transfer".equals(tx.transactionType()) && tx.amount() > 500_000) {
            hits.add("R1_LARGE_NEW_BENEFICIARY");
        }
        if (tx.deviceChangeFlag() && tx.isNightTransaction()) {
            hits.add("R2_DEVICE_CHANGE_NIGHT");
        }
        if (tx.isNewBeneficiary() && tx.amount() < 200) {
            hits.add("R3_VELOCITY_PROXY_SMALL_TEST");
        }
        if ("POS".equals(tx.channel()) && tx.isNightTransaction()) {
            hits.add("R4_HIGH_RISK_HOUR_POS");
        }

        return new RuleResult(hits, !hits.isEmpty());
    }
}
