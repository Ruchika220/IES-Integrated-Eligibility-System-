package com.ies.citizen_service.mapper;

import org.springframework.stereotype.Component;

import com.ies.citizen_service.dto.CitizenRequest;
import com.ies.citizen_service.dto.CitizenResponse;
import com.ies.citizen_service.entity.Citizen;

/**
 * Component responsible for mapping data between {@link CitizenRequest}, 
 * {@link Citizen} entities, and {@link CitizenResponse} objects[cite: 36].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Component
public class CitizenMapper {

    /**
     * Converts a {@link CitizenRequest} payload into a persistent {@link Citizen} entity[cite: 36].
     *
     * @param request the incoming citizen registration request DTO
     * @return the populated {@link Citizen} entity instance
     */
    public Citizen toEntity(CitizenRequest request) {

        return Citizen.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .portalAccess(request.getPortalAccess())
                .dob(request.getDob())
                .gender(request.getGender())
                .aadhaarNumber(request.getAadhaarNumber())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .build();
    }

    /**
     * Converts a persistent {@link Citizen} entity into a {@link CitizenResponse} presentation DTO[cite: 36].
     *
     * @param citizen the database citizen entity
     * @return the populated {@link CitizenResponse} instance
     */
    public CitizenResponse toResponse(Citizen citizen) {

        return CitizenResponse.builder()
                .id(citizen.getId())
                .userId(citizen.getUserId())
                .citizenNumber(citizen.getCitizenNumber())
                .fullName(citizen.getFullName())
                .email(citizen.getEmail())
                .phoneNumber(citizen.getPhoneNumber())
                .portalAccess(citizen.getPortalAccess())
                .dob(citizen.getDob())
                .gender(citizen.getGender())
                .aadhaarNumber(citizen.getAadhaarNumber())
                .address(citizen.getAddress())
                .city(citizen.getCity())
                .state(citizen.getState())
                .pincode(citizen.getPincode())
                .createdAt(citizen.getCreatedAt())
                .build();
    }
}