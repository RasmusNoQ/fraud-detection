package com.fraudstop.ml.dto;

import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

public record TransactionIngestRequest(
        @NotBlank String transactionId,
        Instant timestamp,
        @Positive double amount,
        @NotBlank String state,
        @NotBlank String channel,
        @NotBlank String transactionType,
        @Min(18) @Max(100) int customerAge,
        @Min(0) int accountTenureMonths,
        boolean isNewBeneficiary,
        boolean deviceChangeFlag,
        boolean isNightTransaction,
        @NotNull @Size(min = 28, max = 28) List<Double> vFeatures
) {}
