package com.smartbank.transaction.client;

import com.smartbank.transaction.client.dto.AccountBalanceUpdateRequest;
import com.smartbank.transaction.client.dto.AccountOwnershipResponse;
import com.smartbank.transaction.client.dto.AccountTransferRequest;
import com.smartbank.transaction.client.dto.AccountBalanceResponse;
import com.smartbank.transaction.dto.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
        name = "account-service",
        configuration = com.smartbank.transaction.config.AccountFeignConfig.class
)
public interface AccountServiceClient {

    @PostMapping("/api/accounts/internal/deposit")
    ApiResponse<AccountBalanceResponse> deposit(
            @RequestParam("accountNumber") String accountNumber,
            @RequestBody AccountBalanceUpdateRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey
    );

    @PostMapping("/api/accounts/internal/withdraw")
    void withdraw(
            @RequestParam("accountNumber") String accountNumber,
            @RequestBody AccountBalanceUpdateRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey
    );

    @PostMapping("/api/accounts/internal/transfer")
    void transfer(
            @RequestBody AccountTransferRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey
    );

    @GetMapping("/api/accounts/internal/ownership")
    ApiResponse<AccountOwnershipResponse> checkAccountOwnership(
            @RequestParam("accountNumber") String accountNumber,
            @RequestParam("userId") Long userId
    );


}