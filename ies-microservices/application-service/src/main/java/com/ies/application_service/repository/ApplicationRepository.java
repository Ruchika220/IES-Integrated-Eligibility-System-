package com.ies.application_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ies.application_service.entity.Application;
import com.ies.application_service.enums.ApplicationStatus;

/**
 * Repository interface for managing Application entities[cite: 49].
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    /**
     * Finds an application by its unique application number[cite: 49].
     *
     * @param applicationNumber the application reference number[cite: 49]
     * @return an optional containing the found application[cite: 49]
     */
    Optional<Application> findByApplicationNumber(String applicationNumber);

    /**
     * Checks if an application exists with the given application number[cite: 49].
     *
     * @param applicationNumber the application reference number[cite: 49]
     * @return true if an application exists, false otherwise[cite: 49]
     */
    boolean existsByApplicationNumber(String applicationNumber);

    /**
     * Retrieves a list of applications associated with a specific citizen ID[cite: 49].
     *
     * @param citizenId the citizen identifier[cite: 49]
     * @return a list of applications[cite: 49]
     */
    List<Application> findByCitizenId(Long citizenId);

    /**
     * Retrieves a paginated list of all applications[cite: 49].
     *
     * @param pageable pagination and sorting information[cite: 49]
     * @return a page of applications[cite: 49]
     */
    Page<Application> findAll(Pageable pageable);

    /**
     * Retrieves a paginated list of applications filtered by status[cite: 49].
     *
     * @param status the application status[cite: 49]
     * @param pageable pagination and sorting information[cite: 49]
     * @return a page of filtered applications[cite: 49]
     */
    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);

}