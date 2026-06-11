package com.rewards.api.service;

import com.rewards.api.dto.CustomerRewardResponse;
import com.rewards.api.dto.MonthlyRewardResponse;
import com.rewards.api.dto.RewardPeriod;
import com.rewards.api.dto.RewardsSummaryResponse;
import com.rewards.api.entity.Customer;
import com.rewards.api.entity.Transaction;
import com.rewards.api.exception.CustomerNotFoundException;
import com.rewards.api.exception.InvalidDateRangeException;
import com.rewards.api.repository.CustomerRepository;
import com.rewards.api.repository.TransactionRepository;
import com.rewards.api.util.RewardCalculator;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provides reward summary use cases for customers and date ranges.
 */
@Service
public class RewardsService {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final RewardCalculator rewardCalculator;
    private final int defaultMonths;

    /**
     * Creates a rewards service.
     *
     * @param customerRepository repository for customers
     * @param transactionRepository repository for transactions
     * @param rewardCalculator calculator for transaction points
     * @param defaultMonths default number of report months
     */
    public RewardsService(
            CustomerRepository customerRepository,
            TransactionRepository transactionRepository,
            RewardCalculator rewardCalculator,
            @Value("${rewards.default-months:3}") int defaultMonths
    ) {
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
        this.rewardCalculator = rewardCalculator;
        this.defaultMonths = defaultMonths;
    }

    /**
     * Calculates reward summaries for every customer for the configured default number of months.
     *
     * @return reward summary response for the default reward period
     */
    @Transactional(readOnly = true)
    public RewardsSummaryResponse getRewards() {
        return getRewards(defaultMonths);
    }

    /**
     * Calculates reward summaries for every customer for the requested number of months.
     *
     * @param months number of months to include
     * @return reward summary response for the calculated reward period
     */
    @Transactional(readOnly = true)
    public RewardsSummaryResponse getRewards(int months) {
        RewardPeriod period = resolveRewardPeriod(months);
        List<Transaction> transactions = transactionRepository
                .findByTransactionDateBetween(period.startDate(), period.endDate());

        Map<Customer, List<Transaction>> byCustomer = transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCustomer,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<CustomerRewardResponse> customers = byCustomer.entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getKey().getId()))
                .map(entry -> buildCustomerReward(entry.getKey(), entry.getValue()))
                .toList();

        return new RewardsSummaryResponse(customers);
    }

    /**
     * Calculates reward summaries for one customer for the configured default number of months.
     *
     * @param customerId customer identifier
     * @return reward summary response for the customer in the default reward period
     */
    @Transactional(readOnly = true)
    public CustomerRewardResponse getRewardsForCustomer(Long customerId) {
        return getRewardsForCustomer(customerId, defaultMonths);
    }

    /**
     * Calculates reward summaries for one customer for the requested number of months.
     *
     * @param customerId customer identifier
     * @param months number of months to include
     * @return reward summary response for the customer in the calculated reward period
     */
    @Transactional(readOnly = true)
    public CustomerRewardResponse getRewardsForCustomer(Long customerId, int months) {
        RewardPeriod period = resolveRewardPeriod(months);
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        List<Transaction> transactions = transactionRepository
                .findByCustomerIdAndTransactionDateBetween(customerId, period.startDate(), period.endDate());

        return buildCustomerReward(customer, transactions);
    }

    private CustomerRewardResponse buildCustomerReward(Customer customer, List<Transaction> transactions) {
        Map<YearMonth, Long> monthlyPoints = transactions.stream()
                .collect(Collectors.groupingBy(
                        transaction -> YearMonth.from(transaction.getTransactionDate()),
                        Collectors.summingLong(transaction -> rewardCalculator.calculatePoints(transaction.getAmount()))
                ));

        List<MonthlyRewardResponse> monthlyRewards = monthlyPoints.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new MonthlyRewardResponse(formatMonthName(entry.getKey().getMonth()), entry.getValue()))
                .toList();

        long totalPoints = monthlyRewards.stream()
                .mapToLong(MonthlyRewardResponse::points)
                .sum();

        return new CustomerRewardResponse(customer.getId(), customer.getName(), monthlyRewards, totalPoints);
    }

    private RewardPeriod resolveRewardPeriod(int months) {
        if (months < 1) {
            throw new InvalidDateRangeException("Months must be greater than zero");
        }

        LocalDate latestTransactionDate = transactionRepository.findLatestTransactionDate()
                .orElseThrow(() -> new InvalidDateRangeException("No transactions found for reward calculation"));
        LocalDate endDate = java.time.YearMonth.from(latestTransactionDate).atEndOfMonth();
        LocalDate startDate = java.time.YearMonth.from(latestTransactionDate)
                .minusMonths(months - 1L)
                .atDay(1);

        return new RewardPeriod(startDate, endDate);
    }

    private String formatMonthName(Month month) {
        return month.getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH);
    }
}
