package com.ies.payment_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.ies.payment_service.dto.feign.TransactionResponse;
import com.ies.payment_service.dto.feign.TransferRequest;
import com.ies.payment_service.dto.feign.UpiPaymentRequest;
import com.ies.payment_service.dto.feign.UpiPaymentResponse;

/**
 * OpenFeign client for communicating with the external bank service.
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
     * Initiates and processes a UPI payment transaction.
     *
     * @param request the {@link UpiPaymentRequest} containing UPI payment details
     * @return the {@link UpiPaymentResponse} containing the transaction outcome
     */
    @PostMapping("/upi/pay")
    UpiPaymentResponse pay(
            @RequestBody UpiPaymentRequest request);

    /**
     * Executes a bank fund transfer transaction.
     *
     * @param request the {@link TransferRequest} containing transfer particulars
     * @return the {@link TransactionResponse} containing transaction results
     */
    @PostMapping("/bank/transfer")
    TransactionResponse transfer(
            @RequestBody TransferRequest request);

}