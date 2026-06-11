package com.rewards.api.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * REST integration tests for reward endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RewardsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * Verifies the all-customer rewards endpoint returns expected JSON.
     *
     * @throws Exception when MockMvc fails
     */
    @Test
    @DisplayName("GET /api/rewards/allCustomer returns all customer reward summaries")
    void getRewardsReturnsAllCustomerSummaries() throws Exception {
        mockMvc.perform(get("/api/rewards/allCustomer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers", hasSize(10)))
                .andExpect(jsonPath("$.customers[0].customerName", is("Asha Patel")))
                .andExpect(jsonPath("$.customers[0].monthlyRewards[0].month", is("March")))
                .andExpect(jsonPath("$.customers[0].monthlyRewards[0].points", is(115)))
                .andExpect(jsonPath("$.customers[0].totalPoints", is(425)));
    }

    /**
     * Verifies the all-customer rewards endpoint can use the configured default month period.
     *
     * @throws Exception when MockMvc fails
     */
    @Test
    @DisplayName("GET /api/rewards/allCustomer uses default three-month period")
    void getRewardsUsesDefaultMonthPeriod() throws Exception {
        mockMvc.perform(get("/api/rewards/allCustomer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers", hasSize(10)));
    }

    /**
     * Verifies the all-customer rewards endpoint can use a custom month count.
     *
     * @throws Exception when MockMvc fails
     */
    @Test
    @DisplayName("GET /api/rewards/allCustomer accepts custom months")
    void getRewardsAcceptsCustomMonths() throws Exception {
        mockMvc.perform(get("/api/rewards/allCustomer")
                        .param("months", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customers", hasSize(10)));
    }

    /**
     * Verifies the customer-specific rewards endpoint returns expected JSON.
     *
     * @throws Exception when MockMvc fails
     */
    @Test
    @DisplayName("GET /api/rewards/{customerId} returns one customer summary")
    void getRewardsForCustomerReturnsCustomerSummary() throws Exception {
        mockMvc.perform(get("/api/rewards/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName", is("Brian Smith")))
                .andExpect(jsonPath("$.totalPoints", is(400)));
    }

    /**
     * Verifies invalid month counts return HTTP 400.
     *
     * @throws Exception when MockMvc fails
     */
    @Test
    @DisplayName("Invalid months returns bad request")
    void getRewardsRejectsInvalidMonths() throws Exception {
        mockMvc.perform(get("/api/rewards/allCustomer")
                        .param("months", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Months must be greater than zero")));
    }

    /**
     * Verifies missing customers return HTTP 404.
     *
     * @throws Exception when MockMvc fails
     */
    @Test
    @DisplayName("Missing customer returns not found")
    void getRewardsForCustomerRejectsMissingCustomer() throws Exception {
        mockMvc.perform(get("/api/rewards/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("Customer not found with id: 999")));
    }

    /**
     * Verifies a customer-specific request with a custom months parameter
     * returns only the transactions for the calculated period.
     */
    @Test
    @DisplayName("GET /api/rewards/{customerId}?months=1 returns only latest month for customer")
    void getRewardsForCustomerWithCustomMonths() throws Exception {
        // For customer 1 the latest month (based on seed data) is May and points for May are 60
        mockMvc.perform(get("/api/rewards/1").param("months", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName", is("Asha Patel")))
                .andExpect(jsonPath("$.monthlyRewards", hasSize(1)))
                .andExpect(jsonPath("$.monthlyRewards[0].month", is("May")))
                .andExpect(jsonPath("$.monthlyRewards[0].points", is(60)))
                .andExpect(jsonPath("$.totalPoints", is(60)));
    }

    /**
     * Verifies requests when there are no transactions return a bad request with a clear message.
     * This test clears the transactions table for the application context before invoking the endpoint.
     */
    @Test
    @DisplayName("GET /api/rewards/allCustomer with no transactions returns bad request")
    @DirtiesContext
    void getRewardsWhenNoTransactionsReturnsBadRequest() throws Exception {
        // delete all transactions to simulate empty data set
        try (java.sql.Connection conn = java.sql.DriverManager.getConnection(
                "jdbc:h2:mem:rewards-test-db;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE", "sa", "")) {
            try (java.sql.Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DELETE FROM transactions");
            }
        }

        mockMvc.perform(get("/api/rewards/allCustomer"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("No transactions found for reward calculation")));
    }

    /**
     * Verifies negative month counts return HTTP 400 with the invalid months message.
     */
    @Test
    @DisplayName("GET /api/rewards/allCustomer with negative months returns bad request")
    void getRewardsRejectsNegativeMonths() throws Exception {
        mockMvc.perform(get("/api/rewards/allCustomer").param("months", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Months must be greater than zero")));
    }
}
