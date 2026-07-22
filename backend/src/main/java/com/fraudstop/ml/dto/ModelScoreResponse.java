package com.fraudstop.ml.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record ModelScoreResponse(
        @JsonProperty("transaction_id") String transactionId,
        @JsonProperty("fraud_probability") double fraudProbability,
        @JsonProperty("predicted_fraud") boolean predictedFraud,
        @JsonProperty("top_reasons") List<Map<String, Object>> topReasons
) {}
