package com.bank.bank_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.bank_service.entity.UpiTransaction;

/**
 * Repository interface for data access operations related to UpiTransaction entities[cite: 38].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public interface UpiTransactionRepository
        extends JpaRepository<UpiTransaction, Long> {

    /**
     * Retrieves a UPI transaction by its reference identifier[cite: 38].
     *
     * @param transactionReference the transaction reference[cite: 38]
     * @return an Optional containing the UPI transaction if found[cite: 38]
     */
    Optional<UpiTransaction> findByTransactionReference(
            String transactionReference);

    /**
     * Retrieves a list of UPI transactions sent by a specific UPI ID[cite: 38].
     *
     * @param senderUpiId the sender's UPI identifier[cite: 38]
     * @return a list of UPI transactions[cite: 38]
     */
    List<UpiTransaction> findBySenderUpiId(String senderUpiId);

    /**
     * Retrieves a list of UPI transactions received by a specific UPI ID[cite: 38].
     *
     * @param receiverUpiId the receiver's UPI identifier[cite: 38]
     * @return a list of UPI transactions[cite: 38]
     */
    List<UpiTransaction> findByReceiverUpiId(String receiverUpiId);
    
    /**
     * Retrieves a list of UPI transactions involving the UPI ID either as sender or receiver[cite: 38].
     *
     * @param sender   the sender's UPI identifier[cite: 38]
     * @param receiver the receiver's UPI identifier[cite: 38]
     * @return a list of matching UPI transactions[cite: 38]
     */
    List<UpiTransaction> findBySenderUpiIdOrReceiverUpiId(
            String sender,
            String receiver);
}