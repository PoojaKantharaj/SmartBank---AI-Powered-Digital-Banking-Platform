package com.smartbank.transaction.service;

import com.smartbank.transaction.client.AccountServiceClient;
import com.smartbank.transaction.client.dto.AccountBalanceUpdateRequest;
import com.smartbank.transaction.client.dto.AccountOwnershipResponse;
import com.smartbank.transaction.client.dto.AccountTransferRequest;
import com.smartbank.transaction.dto.request.DepositRequest;
import com.smartbank.transaction.dto.request.TransferRequest;
import com.smartbank.transaction.dto.request.WithdrawalRequest;
import com.smartbank.transaction.dto.response.TransactionResponse;
import com.smartbank.transaction.entity.TransactionEntity;
import com.smartbank.transaction.enums.TransactionStatus;
import com.smartbank.transaction.enums.TransactionType;
import com.smartbank.transaction.exception.IdempotencyConflictException;
import com.smartbank.transaction.exception.TransactionInProgressException;
import com.smartbank.transaction.exception.TransactionNotFoundException;
import com.smartbank.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.MessageDigest;

import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountServiceClient accountServiceClient;

    @Override
    public TransactionResponse deposit(
            DepositRequest request,
            String idempotencyKey,
            Long userId){

        validateAccountOwnership(
                request.getAccountNumber(),
                userId
        );

        String requestHash = generateRequestHash(
                TransactionType.DEPOSIT,
                request.getAccountNumber(),
                null,
                request.getAmount(),
                request.getDescription()
        );

        // 1. Prepare transaction and handle idempotency
        TransactionEntity newTransaction = TransactionEntity.builder()
                .referenceNumber("TXN-" + UUID.randomUUID())
                .sourceAccountNumber(request.getAccountNumber())
                .amount(request.getAmount())
                .transactionType(TransactionType.DEPOSIT)
                .transactionStatus(TransactionStatus.PENDING)
                .description(request.getDescription())
                .idempotencyKey(idempotencyKey)
                .requestHash(requestHash)
                .build();

        TransactionEntity transaction = prepareTransaction(
                newTransaction,
                idempotencyKey,
                requestHash
        );

        // 2. If already successful, return the existing transaction
        if (transaction.getTransactionStatus() == TransactionStatus.SUCCESS) {
            return mapToResponse(transaction);
        }

        // 3. Prepare Account Service request
        AccountBalanceUpdateRequest accountRequest =
                AccountBalanceUpdateRequest.builder()
                        .amount(request.getAmount())
                        .build();

        try {

            // 4. Forward the same idempotency key
            accountServiceClient.deposit(
                    request.getAccountNumber(),
                    accountRequest,
                    idempotencyKey
            );

            // 5. Mark transaction successful
            transaction.setTransactionStatus(TransactionStatus.SUCCESS);
            transaction = transactionRepository.save(transaction);

            return mapToResponse(transaction);

        } catch (RuntimeException exception) {

            // 6. Mark transaction failed
            transaction.setTransactionStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);

            throw exception;
        }
    }

    private TransactionResponse mapToResponse(TransactionEntity transaction) {

        return TransactionResponse.builder()
                .transactionId(transaction.getTransactionId())
                .referenceNumber(transaction.getReferenceNumber())
                .sourceAccountNumber(transaction.getSourceAccountNumber())
                .destinationAccountNumber(transaction.getDestinationAccountNumber())
                .amount(transaction.getAmount())
                .transactionType(transaction.getTransactionType())
                .transactionStatus(transaction.getTransactionStatus())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .build();
    }

    @Override
    public TransactionResponse withdraw(
            WithdrawalRequest request,
            String idempotencyKey,
            Long userId) {

        validateAccountOwnership(
                request.getAccountNumber(),
                userId
        );

        String requestHash = generateRequestHash(
                TransactionType.WITHDRAWAL,
                request.getAccountNumber(),
                null,
                request.getAmount(),
                request.getDescription()
        );

        TransactionEntity newTransaction = TransactionEntity.builder()
                .referenceNumber("TXN-" + UUID.randomUUID())
                .sourceAccountNumber(request.getAccountNumber())
                .amount(request.getAmount())
                .transactionType(TransactionType.WITHDRAWAL)
                .transactionStatus(TransactionStatus.PENDING)
                .description(request.getDescription())
                .idempotencyKey(idempotencyKey)
                .requestHash(requestHash)
                .build();

        TransactionEntity transaction = prepareTransaction(
                newTransaction,
                idempotencyKey,
                requestHash
        );

        // Return the existing transaction if it was already successful.
        if (transaction.getTransactionStatus() == TransactionStatus.SUCCESS) {
            return mapToResponse(transaction);
        }

        AccountBalanceUpdateRequest accountRequest =
                AccountBalanceUpdateRequest.builder()
                        .amount(request.getAmount())
                        .build();

        try {
            accountServiceClient.withdraw(
                    request.getAccountNumber(),
                    accountRequest,
                    idempotencyKey
            );

            transaction.setTransactionStatus(TransactionStatus.SUCCESS);
            transaction = transactionRepository.save(transaction);

            return mapToResponse(transaction);

        } catch (RuntimeException exception) {
            transaction.setTransactionStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            throw exception;
        }
    }

    @Override
    public TransactionResponse transfer(
            TransferRequest request,
            String idempotencyKey,
            Long userId) {

        validateAccountOwnership(
                request.getSourceAccountNumber(),
                userId
        );

        String requestHash = generateRequestHash(
                TransactionType.TRANSFER,
                request.getSourceAccountNumber(),
                request.getDestinationAccountNumber(),
                request.getAmount(),
                request.getDescription()
        );

        TransactionEntity newTransaction = TransactionEntity.builder()
                .referenceNumber("TXN-" + UUID.randomUUID())
                .sourceAccountNumber(request.getSourceAccountNumber())
                .destinationAccountNumber(request.getDestinationAccountNumber())
                .amount(request.getAmount())
                .transactionType(TransactionType.TRANSFER)
                .transactionStatus(TransactionStatus.PENDING)
                .description(request.getDescription())
                .idempotencyKey(idempotencyKey)
                .requestHash(requestHash)
                .build();

        TransactionEntity transaction = prepareTransaction(
                newTransaction,
                idempotencyKey,
                requestHash
        );

        if (transaction.getTransactionStatus() == TransactionStatus.SUCCESS) {
            return mapToResponse(transaction);
        }

        AccountTransferRequest accountRequest =
                AccountTransferRequest.builder()
                        .sourceAccountNumber(request.getSourceAccountNumber())
                        .destinationAccountNumber(request.getDestinationAccountNumber())
                        .amount(request.getAmount())
                        .build();

        try {
            accountServiceClient.transfer(
                    accountRequest,
                    idempotencyKey
            );

            transaction.setTransactionStatus(TransactionStatus.SUCCESS);
            transaction = transactionRepository.save(transaction);

            return mapToResponse(transaction);

        } catch (RuntimeException exception) {
            transaction.setTransactionStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            throw exception;
        }
    }

    private String generateRequestHash(
            TransactionType type,
            String sourceAccount,
            String destinationAccount,
            BigDecimal amount,
            String description) {

        try {
            String requestData = type + ":"
                    + sourceAccount + ":"
                    + destinationAccount + ":"
                    + amount.stripTrailingZeros().toPlainString() + ":"
                    + (description == null ? "" : description);

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    requestData.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Unable to generate request hash", exception
            );
        }
    }

    private TransactionEntity prepareTransaction(
            TransactionEntity newTransaction,
            String idempotencyKey,
            String requestHash) {

        TransactionEntity existing = transactionRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElse(null);

        if (existing != null) {

            if (!existing.getRequestHash().equals(requestHash)) {
                throw new IdempotencyConflictException(
                        "Idempotency key already used for a different request"
                );
            }

            if (existing.getTransactionStatus() == TransactionStatus.SUCCESS) {
                return existing;
            }

            if (existing.getTransactionStatus() == TransactionStatus.PENDING) {
                throw new TransactionInProgressException(
                        "Transaction is already in progress"
                );
            }

            // Atomically claim a FAILED transaction for retry
            int updated = transactionRepository.claimFailedTransaction(
                    idempotencyKey,
                    TransactionStatus.FAILED,
                    TransactionStatus.PENDING
            );

            if (updated == 0) {
                throw new TransactionInProgressException(
                        "Another request is already retrying this transaction"
                );
            }

            return transactionRepository.findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(() -> new IllegalStateException(
                            "Transaction not found after retry claim"
                    ));
        }

        try {
            return transactionRepository.save(newTransaction);

        } catch (org.springframework.dao.DataIntegrityViolationException exception) {

            // Another request may have inserted the same key concurrently.
            TransactionEntity concurrent = transactionRepository
                    .findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(() -> exception);

            if (!concurrent.getRequestHash().equals(requestHash)) {
                throw new IdempotencyConflictException(
                        "Idempotency key already used for a different request"
                );
            }

            if (concurrent.getTransactionStatus() == TransactionStatus.SUCCESS) {
                return concurrent;
            }

            throw new TransactionInProgressException(
                    "Transaction is already being processed"
            );
        }
    }

    @Override
    public Page<TransactionResponse> getAccountTransactions(
            String accountNumber,
            Long userId,
            boolean isAdmin,
            Pageable pageable) {

        if (!isAdmin) {
            validateAccountOwnership(accountNumber, userId);
        }

        Page<TransactionEntity> transactions =
                transactionRepository.findAccountTransactions(
                        accountNumber,
                        pageable
                );

        return transactions.map(this::mapToResponse);
    }

    @Override
    public Page<TransactionResponse> getAccountTransactions(
            String accountNumber,
            TransactionType type,
            TransactionStatus status,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Long userId,
            boolean isAdmin,
            Pageable pageable) {

        if (!isAdmin) {
            validateAccountOwnership(accountNumber, userId);
        }

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }

        Page<TransactionEntity> transactions =
                transactionRepository.findAccountTransactionsWithFilters(
                        accountNumber,
                        type,
                        status,
                        startDate,
                        endDate,
                        pageable
                );

        return transactions.map(this::mapToResponse);
    }

    @Override
    public TransactionResponse getTransactionByReferenceNumber(
            String referenceNumber,
            Long userId,
            boolean isAdmin) {

        TransactionEntity transaction = transactionRepository
                .findByReferenceNumber(referenceNumber)
                .orElseThrow(() -> new TransactionNotFoundException(
                        "Transaction not found with reference number: "
                                + referenceNumber
                ));

        if (!isAdmin) {
            boolean ownsSource = false;
            boolean ownsDestination = false;

            if (transaction.getSourceAccountNumber() != null) {
                try {
                    validateAccountOwnership(
                            transaction.getSourceAccountNumber(),
                            userId
                    );
                    ownsSource = true;
                } catch (AccessDeniedException ignored) {
                    // Check destination account as well.
                }
            }

            if (transaction.getDestinationAccountNumber() != null) {
                try {
                    validateAccountOwnership(
                            transaction.getDestinationAccountNumber(),
                            userId
                    );
                    ownsDestination = true;
                } catch (AccessDeniedException ignored) {
                    // Neither account may belong to this customer.
                }
            }

            if (!ownsSource && !ownsDestination) {
                throw new AccessDeniedException(
                        "You are not authorized to access this transaction"
                );
            }
        }

        return mapToResponse(transaction);
    }

    private void validateAccountOwnership(String accountNumber, Long userId) {

        AccountOwnershipResponse ownershipResponse =
                accountServiceClient
                        .checkAccountOwnership(accountNumber, userId)
                        .getData();
        boolean owned = ownershipResponse.isOwned();
        if (!owned) {
            throw new AccessDeniedException(
                    "You are not authorized to access this account's transactions"
            );
        }
    }
}
