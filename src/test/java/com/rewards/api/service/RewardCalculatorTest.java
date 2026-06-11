package com.rewards.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.rewards.api.util.RewardCalculator;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for reward point calculation rules.
 */
class RewardCalculatorTest {

    private final RewardCalculator rewardCalculator = new RewardCalculator();

    /**
     * Verifies transactions at or below fifty dollars receive no points.
     */
    @Test
    @DisplayName("No points are earned for purchases at or below fifty dollars")
    void calculatePointsReturnsZeroForAmountsAtOrBelowFifty() {
        assertThat(rewardCalculator.calculatePoints(new BigDecimal("0.00"))).isZero();
        assertThat(rewardCalculator.calculatePoints(new BigDecimal("49.99"))).isZero();
        assertThat(rewardCalculator.calculatePoints(new BigDecimal("50.00"))).isZero();
    }

    /**
     * Verifies one point per dollar is earned from fifty-one through one hundred dollars.
     */
    @Test
    @DisplayName("One point per dollar is earned between fifty and one hundred dollars")
    void calculatePointsReturnsMiddleTierPoints() {
        assertThat(rewardCalculator.calculatePoints(new BigDecimal("51.00"))).isEqualTo(1L);
        assertThat(rewardCalculator.calculatePoints(new BigDecimal("75.50"))).isEqualTo(25L);
        assertThat(rewardCalculator.calculatePoints(new BigDecimal("100.00"))).isEqualTo(50L);
    }

    /**
     * Verifies two points per dollar are earned above one hundred dollars.
     */
    @Test
    @DisplayName("Two points per dollar are earned above one hundred dollars")
    void calculatePointsReturnsUpperTierPoints() {
        assertThat(rewardCalculator.calculatePoints(new BigDecimal("101.00"))).isEqualTo(52L);
        assertThat(rewardCalculator.calculatePoints(new BigDecimal("120.00"))).isEqualTo(90L);
        assertThat(rewardCalculator.calculatePoints(new BigDecimal("300.25"))).isEqualTo(450L);
    }

    /**
     * Verifies negative transaction amounts are rejected.
     */
    @Test
    @DisplayName("Negative amounts are rejected")
    void calculatePointsRejectsNegativeAmounts() {
        assertThatThrownBy(() -> rewardCalculator.calculatePoints(new BigDecimal("-1.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Transaction amount must be zero or greater");
    }
}
