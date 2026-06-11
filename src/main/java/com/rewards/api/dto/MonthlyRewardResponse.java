package com.rewards.api.dto;

/**
 * Contains reward points earned by a customer for one calendar month.
 *
 * @param month reward month name derived from transaction date
 * @param points reward points earned in the month
 */
public record MonthlyRewardResponse(String month, long points) {
}
