package com.ies.payment_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.payment_service.entity.PaymentTransaction;

/**
 * Spring Data JPA repository for managing {@link PaymentTransaction} entities.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface PaymentRepository
        extends JpaRepository<PaymentTransaction, Long> {

    /**
     * Finds a payment transaction by its secure payment token.
     *
     * @param paymentToken the unique payment token string
     * @return an {@link Optional} containing the payment transaction if found
     */
    Optional<PaymentTransaction> findByPaymentToken(String paymentToken);

    /**
     * Finds a payment transaction by its application number.
     *
     * @param applicationNumber the unique application number
     * @return an {@link Optional} containing the payment transaction if found
     */
    Optional<PaymentTransaction> findByApplicationNumber(String applicationNumber);

    /**
     * Checks whether a payment transaction exists for the given application number.
     *
     * @param applicationNumber the unique application number
     * @return true if a transaction exists, false otherwise
     */
    boolean existsByApplicationNumber(String applicationNumber);

}