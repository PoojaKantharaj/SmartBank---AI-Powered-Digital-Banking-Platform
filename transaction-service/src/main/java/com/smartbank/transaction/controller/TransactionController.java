package com.smartbank.transaction.controller;

import com.smartbank.transaction.dto.request.DepositRequest;
import com.smartbank.transaction.dto.request.TransferRequest;
import com.smartbank.transaction.dto.request.WithdrawalRequest;
import com.smartbank.transaction.dto.response.TransactionResponse;
import com.smartbank.transaction.enums.TransactionStatus;
import com.smartbank.transaction.enums.TransactionType;
import com.smartbank.transaction.service.TransactionService;
import org.springframework.security.oauth2.jwt.Jwt;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @Valid @RequestBody DepositRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.parseLong(jwt.getSubject());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.deposit(
                        request, idempotencyKey, userId
                ));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @Valid @RequestBody WithdrawalRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.parseLong(jwt.getSubject());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.withdraw(
                        request, idempotencyKey, userId
                ));
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            @Valid @RequestBody TransferRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.parseLong(jwt.getSubject());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.transfer(
                        request, idempotencyKey, userId
                ));
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<Page<TransactionResponse>> getAccountTransactions(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal Jwt jwt,

            @RequestParam(required = false)
            TransactionType type,

            @RequestParam(required = false)
            TransactionStatus status,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = Long.parseLong(jwt.getSubject());

        boolean isAdmin =
                "ADMIN".equals(jwt.getClaimAsString("role"));

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return ResponseEntity.ok(
                transactionService.getAccountTransactions(
                        accountNumber,
                        type,
                        status,
                        startDate,
                        endDate,
                        userId,
                        isAdmin,
                        pageable
                )
        );
    }

    @GetMapping("/reference/{referenceNumber}")
    public ResponseEntity<TransactionResponse> getTransactionByReferenceNumber(
            @PathVariable String referenceNumber,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.parseLong(jwt.getSubject());

        boolean isAdmin =
                "ADMIN".equals(jwt.getClaimAsString("role"));

        TransactionResponse response =
                transactionService.getTransactionByReferenceNumber(
                        referenceNumber,
                        userId,
                        isAdmin
                );

        return ResponseEntity.ok(response);
    }
}