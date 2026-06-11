package com.rewards.api.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

/**
 * Calculates reward points for purchase amounts using the retailer rules.
 */
@Component
public class RewardCalculator {

    private static final long FIRST_THRESHOLD = 50L;
    private static final long SECOND_THRESHOLD = 100L;

    /**
     * Calculates reward points for a single transaction.
     *
     * @param amount purchase amount
     * @return points earned for the transaction
     */
    public long calculatePoints(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("Transaction amount must be zero or greater");
        }

        long wholeDollars = amount.setScale(0, RoundingMode.DOWN).longValue();
        long points = 0L;

        if (wholeDollars > SECOND_THRESHOLD) {
            points += (wholeDollars - SECOND_THRESHOLD) * 2L;
            points += SECOND_THRESHOLD - FIRST_THRESHOLD;
        } else if (wholeDollars > FIRST_THRESHOLD) {
            points += wholeDollars - FIRST_THRESHOLD;
        }

        return points;
    }
}
