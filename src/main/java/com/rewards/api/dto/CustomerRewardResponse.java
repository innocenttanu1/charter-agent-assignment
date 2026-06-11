package com.rewards.api.dto;

import java.util.List;

/**
 * Contains monthly and total reward points for a customer.
 *
 * @param customerId customer identifier
 * @param customerName customer display name
 * @param monthlyRewards monthly reward point breakdown
 * @param totalPoints total points for the requested period
 */
public record CustomerRewardResponse(
        Long customerId,
        String customerName,
        List<MonthlyRewardResponse> monthlyRewards,
        long totalPoints
) {
}
