package com.ies.application_service.util;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Utility component for generating unique application reference numbers[cite: 55].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class ApplicationNumberGenerator {

    /**
     * Generates a unique application number based on the current date and a random UUID string[cite: 55].
     *
     * @return the generated application reference number[cite: 55]
     */
    public String generate() {

        String date = LocalDate.now()
                .format(DateTimeFormatter.BASIC_ISO_DATE);

        String random = UUID.randomUUID()
                .toString()
                .substring(0, 6)
                .toUpperCase();

        return "APP-" + date + "-" + random;
    }

}