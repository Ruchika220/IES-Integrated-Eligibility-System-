package com.ies.benefit_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ies.benefit_service.dto.feign.TransactionResponse;
import com.ies.benefit_service.dto.feign.TransferRequest;

/**
 * OpenFeign client for communicating with the bank-service microservice.[cite: 8]
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@FeignClient(
		name = "bank-service",
		url = "http://bank-service:9000")
public interface BankFeignClient {

    /**
     * Initiates a fund transfer transaction through the bank service.[cite: 8]
     *
     * @param request the {@link TransferRequest} containing transfer details[cite: 8]
     * @return a {@link TransactionResponse} carrying the transaction status and reference[cite: 8]
     */
    @PostMapping("/bank/transfer")
    TransactionResponse transfer(
            @RequestBody TransferRequest request);

}