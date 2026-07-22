package com.fraudstop.ml.service;

import com.fraudstop.ml.dto.ModelScoreRequest;
import com.fraudstop.ml.dto.ModelScoreResponse;
import com.fraudstop.ml.dto.TransactionIngestRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;

@Service
public class ModelScoringClient {

    private final WebClient webClient;

    public ModelScoringClient(WebClient modelServiceWebClient) {
        this.webClient = modelServiceWebClient;
    }

    public ModelScoreResponse score(TransactionIngestRequest tx) {
        ModelScoreRequest request = new ModelScoreRequest(
                tx.transactionId(),
                tx.timestamp() != null ? tx.timestamp() : Instant.now(),
                tx.amount(),
                tx.state(),
                tx.channel(),
                tx.transactionType(),
                tx.customerAge(),
                tx.accountTenureMonths(),
                tx.isNewBeneficiary(),
                tx.deviceChangeFlag(),
                tx.isNightTransaction(),
                tx.vFeatures()
        );

        // Synchronous call on purpose: the ingest endpoint needs the score before it can
        // persist a decision or trigger a notification. If throughput ever demands it,
        // this is the seam where you'd switch to a reactive/async chain or introduce Kafka
        // between ingest and scoring - the rest of the pipeline wouldn't need to change.
        return webClient.post()
                .uri("/score")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ModelScoreResponse.class)
                .block();
    }
}
