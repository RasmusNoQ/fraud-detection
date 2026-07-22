package com.fraudstop.ml.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fraudstop.ml.dto.ModelScoreResponse;
import com.fraudstop.ml.dto.TransactionIngestRequest;
import com.fraudstop.ml.entity.ScoredTransaction;
import com.fraudstop.ml.repository.ScoredTransactionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class FraudDecisionService {

    private final ModelScoringClient modelScoringClient;
    private final RuleEngineService ruleEngineService;
    private final ScoredTransactionRepository repository;
    private final EmailNotificationService emailNotificationService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public FraudDecisionService(ModelScoringClient modelScoringClient,
                                 RuleEngineService ruleEngineService,
                                 ScoredTransactionRepository repository,
                                 EmailNotificationService emailNotificationService) {
        this.modelScoringClient = modelScoringClient;
        this.ruleEngineService = ruleEngineService;
        this.repository = repository;
        this.emailNotificationService = emailNotificationService;
    }

    /**
     * The core pipeline for a single transaction:
     *   1. call the model service for a fraud probability + SHAP reasons
     *   2. run the deterministic rule engine alongside it
     *   3. combine both into a final review decision
     *   4. persist everything (this is what the dashboard queries read from)
     *   5. fire an email notification if the transaction needs review
     */
    public ScoredTransaction processTransaction(TransactionIngestRequest tx) {
        ModelScoreResponse modelResult = modelScoringClient.score(tx);
        RuleEngineService.RuleResult ruleResult = ruleEngineService.evaluate(tx);

        boolean finalReviewFlag = modelResult.predictedFraud() || ruleResult.flagged();

        String topReasonsJson;
        try {
            topReasonsJson = objectMapper.writeValueAsString(modelResult.topReasons());
        } catch (Exception e) {
            topReasonsJson = "[]";
        }

        ScoredTransaction scored = ScoredTransaction.builder()
                .transactionId(tx.transactionId())
                .timestamp(tx.timestamp() != null ? tx.timestamp() : Instant.now())
                .amount(tx.amount())
                .state(tx.state())
                .channel(tx.channel())
                .transactionType(tx.transactionType())
                .customerAge(tx.customerAge())
                .accountTenureMonths(tx.accountTenureMonths())
                .isNewBeneficiary(tx.isNewBeneficiary())
                .deviceChangeFlag(tx.deviceChangeFlag())
                .isNightTransaction(tx.isNightTransaction())
                .fraudProbability(modelResult.fraudProbability())
                .predictedFraud(modelResult.predictedFraud())
                .ruleFlagged(ruleResult.flagged())
                .ruleHitsCsv(String.join(",", ruleResult.hitRuleIds()))
                .finalReviewFlag(finalReviewFlag)
                .topReasonsJson(topReasonsJson)
                .scoredAt(Instant.now())
                .build();

        ScoredTransaction saved = repository.save(scored);
        emailNotificationService.notifyIfFlagged(saved);
        return saved;
    }
}
