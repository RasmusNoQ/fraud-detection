package com.fraudstop.ml.service;

import com.fraudstop.ml.dto.TransactionIngestRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Stands in for a real core-banking transaction feed. Generates a
 * synthetic transaction on a fixed interval and pushes it through the
 * exact same pipeline a live transaction would go through
 * (FraudDecisionService -> model service -> rules -> DB -> notification).
 *
 * In production, delete this class and instead have your real
 * transaction source call TransactionController's ingest endpoint (or,
 * at higher throughput, publish to a Kafka topic that a consumer feeds
 * into the same FraudDecisionService).
 */
@Service
public class TransactionSimulatorService {

    private static final Logger log = LoggerFactory.getLogger(TransactionSimulatorService.class);
    private static final Random RNG = new Random();
    private static final AtomicInteger COUNTER = new AtomicInteger(1);

    private static final List<String> STATES = List.of(
            "Lagos", "FCT", "Rivers", "Kano", "Oyo", "Anambra", "Delta", "Kaduna",
            "Ogun", "Enugu", "Edo", "Plateau", "Cross River", "Imo", "Kwara"
    ); // weighted subset - real 36+FCT list lives in the batch pipeline's generate_dataset.py

    private static final List<String> CHANNELS = List.of(
            "Mobile App", "USSD", "POS", "Internet Banking", "ATM", "Bank Teller");
    private static final List<String> TX_TYPES = List.of(
            "Transfer", "Bills Payment", "POS Purchase", "Airtime/Data", "ATM Withdrawal", "Merchant Payment");

    private final FraudDecisionService fraudDecisionService;
    private final boolean enabled;

    public TransactionSimulatorService(FraudDecisionService fraudDecisionService,
                                        @Value("${simulator.enabled}") boolean enabled) {
        this.fraudDecisionService = fraudDecisionService;
        this.enabled = enabled;
    }

    @Scheduled(fixedRateString = "${simulator.interval-ms}")
    public void generateAndProcessTransaction() {
        if (!enabled) return;

        try {
            TransactionIngestRequest tx = randomTransaction();
            fraudDecisionService.processTransaction(tx);
        } catch (Exception e) {
            // A single bad simulated transaction should never kill the scheduled job
            log.warn("Simulator: failed to process a transaction: {}", e.getMessage());
        }
    }

    private TransactionIngestRequest randomTransaction() {
        boolean simulateFraudy = RNG.nextDouble() < 0.05; // occasionally bias toward risky-looking transactions

        double amount = simulateFraudy
                ? (RNG.nextBoolean() ? 50 + RNG.nextDouble() * 500 : 500_000 + RNG.nextDouble() * 2_000_000)
                : 500 + RNG.nextDouble() * 80_000;

        List<Double> vFeatures = RNG.doubles(28, -1.0, 1.0).boxed().toList();
        // nudge a couple of components the way the trained model expects fraud-like signal to look
        if (simulateFraudy) {
            vFeatures = new java.util.ArrayList<>(vFeatures);
            vFeatures.set(13, -1.5 - RNG.nextDouble()); // index of V14
            vFeatures.set(9, -1.2 - RNG.nextDouble());  // index of V10
        }

        return new TransactionIngestRequest(
                "NGSIM" + COUNTER.getAndIncrement(),
                Instant.now(),
                Math.round(amount * 100.0) / 100.0,
                STATES.get(RNG.nextInt(STATES.size())),
                CHANNELS.get(RNG.nextInt(CHANNELS.size())),
                TX_TYPES.get(RNG.nextInt(TX_TYPES.size())),
                18 + RNG.nextInt(50),
                RNG.nextInt(120),
                simulateFraudy ? RNG.nextDouble() < 0.7 : RNG.nextDouble() < 0.1,
                simulateFraudy ? RNG.nextDouble() < 0.5 : RNG.nextDouble() < 0.05,
                simulateFraudy ? RNG.nextDouble() < 0.5 : RNG.nextDouble() < 0.12,
                vFeatures
        );
    }
}
