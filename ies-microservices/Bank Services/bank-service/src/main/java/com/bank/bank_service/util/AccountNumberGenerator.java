package com.bank.bank_service.util;

import java.util.Random;

/**
 * Utility class for generating unique account numbers[cite: 43].
 *
 * @author Bank Development Team
 * @version 1.0
 * @since 2026
 */
public class AccountNumberGenerator {

    private AccountNumberGenerator() {}

    /**
     * Generates a random 12-digit account number string[cite: 43].
     *
     * @return the generated account number[cite: 43]
     */
    public static String generate() {

        Random random = new Random();

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < 12; i++) {
            sb.append(random.nextInt(10));
        }

        return sb.toString();
    }
}