package com.ies.payment_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ies.payment_service.enums.PaymentMode;
import com.ies.payment_service.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity representing a payment transaction record in the database.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Entity
@Table(name = "payment_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransaction {

    /** The internal primary key identifier. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The unique payment reference tracking code. */
    @Column(nullable = false, unique = true)
    private String paymentReference;

    /** The internal application ID linked to the payment. */
    @Column(nullable = false)
    private Long applicationId;

    /** The application number associated with the transaction. */
    @Column(nullable = false, unique = true)
    private String applicationNumber;

    /** The monetary processing fee amount. */
    @Column(nullable = false)
    private BigDecimal processingFee;

    /** The current status of the payment. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus;

    /** The payment mode or method utilized. */
    @Enumerated(EnumType.STRING)
    private PaymentMode paymentMethod;

    /** The secure payment token generated for the transaction. */
    @Column(unique = true)
    private String paymentToken;

    /** The expiration timestamp for the payment token. */
    private LocalDateTime tokenExpiry;

    /** The sender's UPI identification address if paid via UPI. */
    private String senderUpiId;

    /** The external bank transaction reference identifier. */
    private String bankTransactionReference;

    /** The timestamp indicating when the payment was successfully completed. */
    private LocalDateTime paidAt;

    /** The timestamp when the record was initially created. */
    private LocalDateTime createdAt;

    /** The timestamp when the record was last updated. */
    private LocalDateTime updatedAt;

    /**
     * Pre-persist lifecycle callback to initialize timestamps and default payment status.
     */
    @PrePersist
    public void prePersist() {

        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        if (paymentStatus == null) {
            paymentStatus = PaymentStatus.PENDING;
        }
    }

    /**
     * Pre-update lifecycle callback to refresh the update timestamp.
     */
    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

}