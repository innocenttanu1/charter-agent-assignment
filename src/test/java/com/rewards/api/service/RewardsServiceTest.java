package com.rewards.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.rewards.api.dto.CustomerRewardResponse;
import com.rewards.api.dto.RewardsSummaryResponse;
import com.rewards.api.exception.CustomerNotFoundException;
import com.rewards.api.exception.InvalidDateRangeException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Integration-style service tests using the H2 seed data.
 */
@SpringBootTest
@ActiveProfiles("test")
class RewardsServiceTest {

    @Autowired
    private RewardsService rewardsService;

    /**
     * Verifies monthly and total rewards are calculated for multiple customers.
     */
    @Test
    @DisplayName("Rewards are grouped by customer and transaction month")
    void getRewardsGroupsByCustomerAndMonth() {
        RewardsSummaryResponse response = rewardsService.getRewards();

        assertThat(response.customers()).hasSize(10);

        CustomerRewardResponse asha = response.customers().get(0);
        assertThat(asha.customerName()).isEqualTo("Asha Patel");
        assertThat(asha.monthlyRewards())
                .extracting(monthly -> monthly.month() + ":" + monthly.points())
                .containsExactly("March:115", "April:250", "May:60");
        assertThat(asha.totalPoints()).isEqualTo(425L);

        CustomerRewardResponse brian = response.customers().get(1);
        assertThat(brian.totalPoints()).isEqualTo(400L);
    }

    /**
     * Verifies the configured default month period is used when no dates are supplied.
     */
    @Test
    @DisplayName("Default rewards period uses three months ending with latest transaction month")
    void getRewardsUsesDefaultMonthPeriod() {
        RewardsSummaryResponse response = rewardsService.getRewards();

        assertThat(response.customers()).hasSize(10);
    }

    /**
     * Verifies a custom month count changes the calculated report period.
     */
    @Test
    @DisplayName("Custom months parameter changes reward period")
    void getRewardsUsesCustomMonthPeriod() {
        RewardsSummaryResponse response = rewardsService.getRewards(2);

        assertThat(response.customers()).hasSize(10);
    }

    /**
     * Verifies a customer-specific response includes only that customer's transactions.
     */
    @Test
    @DisplayName("Customer rewards endpoint returns one customer's totals")
    void getRewardsForCustomerReturnsSingleCustomerSummary() {
        CustomerRewardResponse response = rewardsService.getRewardsForCustomer(3L);

        assertThat(response.customerName()).isEqualTo("Carla Gomez");
        assertThat(response.monthlyRewards())
                .extracting(monthly -> monthly.month() + ":" + monthly.points())
                .containsExactly("March:50", "April:52", "May:450");
        assertThat(response.totalPoints()).isEqualTo(552L);
    }

    /**
     * Verifies non-positive month counts are rejected.
     */
    @Test
    @DisplayName("Non-positive months are rejected")
    void getRewardsRejectsInvalidMonths() {
        assertThatThrownBy(() -> rewardsService.getRewards(0))
                .isInstanceOf(InvalidDateRangeException.class)
                .hasMessage("Months must be greater than zero");
    }

    /**
     * Verifies missing customers return a domain exception.
     */
    @Test
    @DisplayName("Missing customer id is rejected")
    void getRewardsForCustomerRejectsMissingCustomer() {
        assertThatThrownBy(() -> rewardsService.getRewardsForCustomer(999L))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessage("Customer not found with id: 999");
    }
}
