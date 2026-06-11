package com.rewards.api.controller;

import com.rewards.api.dto.CustomerRewardResponse;
import com.rewards.api.dto.RewardsSummaryResponse;
import com.rewards.api.service.RewardsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes REST endpoints for customer reward point summaries.
 */
@RestController
@RequestMapping("/api/rewards")
public class RewardsController {

    private final RewardsService rewardsService;

    /**
     * Creates a rewards controller.
     *
     * @param rewardsService service that calculates reward summaries
     */
    public RewardsController(RewardsService rewardsService) {
        this.rewardsService = rewardsService;
    }

    /**
     * Returns reward points for all customers in a configured reward period.
     *
     * @param months optional number of months to include
     * @return reward summaries grouped by customer and month
     */
    @GetMapping("/allCustomer")
    public RewardsSummaryResponse getRewards(@RequestParam(required = false) Integer months) {
        if (months != null) {
            return rewardsService.getRewards(months);
        }
        return rewardsService.getRewards();
    }

    /**
     * Returns reward points for one customer in a configured reward period.
     *
     * @param customerId customer identifier
     * @param months optional number of months to include
     * @return reward summary grouped by month for the customer
     */
    @GetMapping("/{customerId}")
    public CustomerRewardResponse getRewardsForCustomer(
            @PathVariable Long customerId,
            @RequestParam(required = false) Integer months
    ) {
        if (months != null) {
            return rewardsService.getRewardsForCustomer(customerId, months);
        }
        return rewardsService.getRewardsForCustomer(customerId);
    }
}
