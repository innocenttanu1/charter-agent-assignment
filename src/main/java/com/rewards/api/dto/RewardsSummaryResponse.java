package com.rewards.api.dto;

import java.util.List;

/**
 * Contains reward summaries for all customers in a requested month period.
 *
 * @param customers customer reward summaries
 */
public record RewardsSummaryResponse(
        List<CustomerRewardResponse> customers
) {
}
