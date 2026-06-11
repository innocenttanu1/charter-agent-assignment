package com.rewards.api.dto;

import java.time.LocalDate;

/**
 * Represents the inclusive date range used for a reward report.
 *
 * @param startDate first date included in the report
 * @param endDate last date included in the report
 */
public record RewardPeriod(LocalDate startDate, LocalDate endDate) {
}
