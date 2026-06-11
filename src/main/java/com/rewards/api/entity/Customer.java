package com.rewards.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Represents a customer enrolled in the retailer rewards program.
 */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Creates an empty customer for JPA.
     */
    protected Customer() {
    }

    /**
     * Creates a customer instance.
     *
     * @param id customer identifier
     * @param name customer display name
     * @param email customer email address
     */
    public Customer(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    /**
     * Returns the customer identifier.
     *
     * @return customer id
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the customer display name.
     *
     * @return customer name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the customer email address.
     *
     * @return customer email
     */
    public String getEmail() {
        return email;
    }
}
