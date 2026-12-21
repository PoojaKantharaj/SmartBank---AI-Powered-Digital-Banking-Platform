
package com.smartbank.transaction.service;

import com.smartbank.transaction.dto.request.DepositRequest;
import com.smartbank.transaction.dto.request.TransferRequest;
import com.smartbank.transaction.dto.request.WithdrawalRequest;
import com.smartbank.transaction.dto.response.TransactionResponse;
import com.smartbank.transaction.enums.TransactionStatus;
import com.smartbank.transaction.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface TransactionService {

    TransactionResponse deposit(
            DepositRequest request,
            String idempotencyKey,
            Long userId
    );

    TransactionResponse withdraw(
            WithdrawalRequest request,
            String idempotencyKey,
            Long userId
    );

    TransactionResponse transfer(
            TransferRequest request,
            String idempotencyKey,
            Long userId
    );

    Page<TransactionResponse> getAccountTransactions(
            String accountNumber,
            Long userId,
            boolean isAdmin,
            Pageable pageable
    );

    Page<TransactionResponse> getAccountTransactions(
            String accountNumber,
            TransactionType type,
            TransactionStatus status,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Long userId,
            boolean isAdmin,
            Pageable pageable
    );

    TransactionResponse getTransactionByReferenceNumber(
            String referenceNumber,
            Long userId,
            boolean isAdmin
    );
}
