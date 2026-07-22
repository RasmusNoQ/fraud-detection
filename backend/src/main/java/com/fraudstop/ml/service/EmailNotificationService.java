package com.fraudstop.ml.service;

import com.fraudstop.ml.entity.ScoredTransaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;
    private final String fraudDeskEmail;

    public EmailNotificationService(JavaMailSender mailSender,
                                     @Value("${fraud.desk-email}") String fraudDeskEmail) {
        this.mailSender = mailSender;
        this.fraudDeskEmail = fraudDeskEmail;
    }

    public void notifyIfFlagged(ScoredTransaction tx) {
        if (!tx.isFinalReviewFlag()) return;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(fraudDeskEmail);
        message.setSubject(String.format(Locale.ROOT, "[Fraud Review] %s - %.1f%% risk (%s)",
                tx.getTransactionId(), tx.getFraudProbability() * 100, tx.getState()));
        message.setText(buildBody(tx));

        try {
            mailSender.send(message);
        } catch (Exception e) {
            // A notification failure must never break the ingest/scoring path - log and move on.
            // In production, push this to a retry queue instead of just logging.
            log.error("Failed to send fraud notification email for {}: {}", tx.getTransactionId(), e.getMessage());
        }
    }

    private String buildBody(ScoredTransaction tx) {
        return """
                Transaction flagged for review.

                Transaction ID: %s
                Amount:         NGN %,.2f
                State:          %s
                Channel:        %s
                Type:           %s

                Model risk score: %.1f%%
                Rule engine hits: %s

                Top model reasons:
                %s

                Please review in the fraud dashboard.
                """.formatted(
                tx.getTransactionId(), tx.getAmount(), tx.getState(), tx.getChannel(), tx.getTransactionType(),
                tx.getFraudProbability() * 100,
                tx.isRuleFlagged() ? tx.getRuleHitsCsv() : "none",
                tx.getTopReasonsJson()
        );
    }
}
