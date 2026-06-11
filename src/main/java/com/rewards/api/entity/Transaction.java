package com.rewards.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents one purchase transaction used to calculate reward points.
 */
@Entity(name = "PurchaseTransaction")
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    /**
     * Creates an empty transaction for JPA.
     */
    protected Transaction() {
    }

    /**
     * Creates a transaction instance.
     *
     * @param id transaction identifier
     * @param customer customer that made the purchase
     * @param amount purchase amount
     * @param transactionDate date of purchase
     */
    public Transaction(Long id, Customer customer, BigDecimal amount, LocalDate transactionDate) {
        this.id = id;
        this.customer = customer;
        this.amount = amount;
        this.transactionDate = transactionDate;
    }

    /**
     * Returns the transaction identifier.
     *
     * @return transaction id
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the customer that made the purchase.
     *
     * @return purchase customer
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Returns the purchase amount.
     *
     * @return transaction amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Returns the purchase date.
     *
     * @return transaction date
     */
    public LocalDate getTransactionDate() {
        return transactionDate;
    }
}
