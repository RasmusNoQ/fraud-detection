package com.fraudstop.ml.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/**
 * Mirrors the `Transaction` pydantic model in model-service/app.py exactly.
 * IMPORTANT: FastAPI/pydantic expects snake_case field names in the JSON
 * body, but Java/Jackson defaults to camelCase - the @JsonProperty
 * annotations below are what make these two sides actually agree on the
 * wire format. Without them, every field would silently fail validation
 * on the Python side (or worse, pydantic would just use its defaults).
 */
public record ModelScoreRequest(
        @JsonProperty("transaction_id") String transactionId,
        @JsonProperty("timestamp") Instant timestamp,
        @JsonProperty("amount") double amount,
        @JsonProperty("state") String state,
        @JsonProperty("channel") String channel,
        @JsonProperty("transaction_type") String transactionType,
        @JsonProperty("customer_age") int customerAge,
        @JsonProperty("account_tenure_months") int accountTenureMonths,
        @JsonProperty("is_new_beneficiary") boolean isNewBeneficiary,
        @JsonProperty("device_change_flag") boolean deviceChangeFlag,
        @JsonProperty("is_night_transaction") boolean isNightTransaction,
        @JsonProperty("v_features") List<Double> vFeatures
) {}

