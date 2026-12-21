package com.smartbank.account.controller;

import com.smartbank.account.dto.request.AccountBalanceUpdateRequest;
import com.smartbank.account.dto.request.AccountTransferRequest;
import com.smartbank.account.dto.response.AccountBalanceResponse;
import com.smartbank.account.dto.response.AccountOwnershipResponse;
import com.smartbank.account.dto.response.ApiResponse;
import com.smartbank.account.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/accounts/internal")
@RequiredArgsConstructor
public class InternalAccountController {

    private final AccountService accountService;

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<AccountBalanceResponse>> deposit(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestParam String accountNumber,
            @Valid @RequestBody AccountBalanceUpdateRequest request) {

        AccountBalanceResponse response =
                accountService.deposit(accountNumber, request, idempotencyKey);

        return ResponseEntity.ok(
                ApiResponse.<AccountBalanceResponse>builder()
                        .success(true)
                        .message("Amount deposited successfully")
                        .data(response)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<AccountBalanceResponse>> withdraw(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestParam String accountNumber,
            @Valid @RequestBody AccountBalanceUpdateRequest request) {

        AccountBalanceResponse response =
                accountService.withdraw(accountNumber, request, idempotencyKey);

        return ResponseEntity.ok(
                ApiResponse.<AccountBalanceResponse>builder()
                        .success(true)
                        .message("Amount withdrawn successfully")
                        .data(response)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<Void>> transfer(
            @RequestBody @Valid AccountTransferRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {

        accountService.transfer(
                request.getSourceAccountNumber(),
                request.getDestinationAccountNumber(),
                AccountBalanceUpdateRequest.builder()
                        .amount(request.getAmount())
                        .build(),
                idempotencyKey
        );

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .success(true)
                        .message("Transfer completed successfully")
                        .data(null)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @GetMapping("/ownership")
    public ResponseEntity<ApiResponse<AccountOwnershipResponse>> checkAccountOwnership(
            @RequestParam String accountNumber,
            @RequestParam Long userId) {

        boolean owned = accountService.isAccountOwnedByUser(
                accountNumber,
                userId
        );

        AccountOwnershipResponse response = AccountOwnershipResponse.builder()
                .accountNumber(accountNumber)
                .customerId(null)
                .owned(owned)
                .build();

        return ResponseEntity.ok(
                ApiResponse.<AccountOwnershipResponse>builder()
                        .success(true)
                        .message("Account ownership checked successfully")
                        .data(response)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }
}