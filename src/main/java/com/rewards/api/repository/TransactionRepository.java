package com.rewards.api.repository;

import com.rewards.api.entity.Transaction;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Provides database access for purchase transactions.
 */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Finds transactions for a customer during an inclusive date range.
     *
     * @param customerId customer identifier
     * @param startDate inclusive start date
     * @param endDate inclusive end date
     * @return matching transactions
     */
    List<Transaction> findByCustomerIdAndTransactionDateBetween(Long customerId, LocalDate startDate, LocalDate endDate);

    /**
     * Finds all transactions during an inclusive date range.
     *
     * @param startDate inclusive start date
     * @param endDate inclusive end date
     * @return matching transactions
     */
    List<Transaction> findByTransactionDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Finds the latest transaction date available in the transaction table.
     *
     * @return latest transaction date when transactions exist
     */
    @Query("select max(transaction.transactionDate) from PurchaseTransaction transaction")
    Optional<LocalDate> findLatestTransactionDate();
}
