package com.rewards.api.repository;

import com.rewards.api.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Provides database access for customer records.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
