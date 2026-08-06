package com.ies.citizen_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object used for synchronizing user account credentials 
 * and profile attributes across microservices.
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CitizenUserRequest {

    /**
     * The display name of the user account.
     */
    private String name;

    /**
     * The email login credential.
     */
    private String email;

    /**
     * The authentication password string.
     */
    private String password;

    /**
     * Contact telephone number.
     */
    private String phoneNumber;
}