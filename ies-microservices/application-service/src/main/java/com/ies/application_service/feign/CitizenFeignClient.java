package com.ies.application_service.feign;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ies.application_service.dto.feign.CitizenResponse;

/**
 * Feign client interface for communicating with the citizen service[cite: 38].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(name = "citizen-service")
public interface CitizenFeignClient {

    /**
     * Retrieves citizen details by citizen ID[cite: 38].
     *
     * @param id the citizen identifier[cite: 38]
     * @return the citizen response[cite: 38]
     */
    @GetMapping("/citizens/{id}")
    CitizenResponse getCitizenById(@PathVariable("id") Long id);

    /**
     * Retrieves citizen details by user UUID[cite: 38].
     *
     * @param userId the user UUID[cite: 38]
     * @return the citizen response[cite: 38]
     */
    @GetMapping("/citizens/user/{userId}")
    CitizenResponse getCitizenByUserId(@PathVariable("userId") UUID userId);

    /**
     * Retrieves citizen details by citizen reference number[cite: 38].
     *
     * @param citizenNumber the citizen number[cite: 38]
     * @return the citizen response[cite: 38]
     */
    @GetMapping("/citizens/number/{citizenNumber}")
    CitizenResponse getCitizenByCitizenNumber(
            @PathVariable("citizenNumber") String citizenNumber);

    /**
     * Retrieves the profile of the currently authenticated citizen[cite: 38].
     *
     * @return the citizen response[cite: 38]
     */
    @GetMapping("/citizens/me")
    CitizenResponse getMyProfile();
    
    /**
     * Internal endpoint to retrieve citizen details by ID[cite: 38].
     *
     * @param id the citizen identifier[cite: 38]
     * @return the citizen response[cite: 38]
     */
    @GetMapping("/citizens/internal/{id}")
    CitizenResponse getInternalCitizenById(
            @PathVariable("id") Long id);
}