package com.bank.bank_service.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Utility class for generating formatted transaction reference strings[cite: 44].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public class TransactionReferenceGenerator {

    private TransactionReferenceGenerator() {
    }

    /**
     * Generates a unique transaction reference incorporating timestamp and UUID[cite: 44].
     *
     * @return the generated transaction reference string[cite: 44]
     */
    public static String generate() {

        return "TXN-"
                + LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-"
                + UUID.randomUUID()
                        .toString()
                        .substring(0, 6)
                        .toUpperCase();
    }
}