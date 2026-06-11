package com.rewards.api.exception;

/**
 * Indicates that a requested customer could not be found.
 */
public class CustomerNotFoundException extends RuntimeException {

    /**
     * Creates an exception for the missing customer id.
     *
     * @param customerId missing customer identifier
     */
    public CustomerNotFoundException(Long customerId) {
        super("Customer not found with id: " + customerId);
    }
}
