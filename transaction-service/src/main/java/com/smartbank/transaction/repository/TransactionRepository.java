package com.smartbank.transaction.repository;

import com.smartbank.transaction.entity.TransactionEntity;
import com.smartbank.transaction.enums.TransactionStatus;
import com.smartbank.transaction.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<TransactionEntity, Long> {

    Optional<TransactionEntity> findByReferenceNumber(String referenceNumber);

    @Query("""
            SELECT t FROM TransactionEntity t
            WHERE t.sourceAccountNumber = :accountNumber
               OR t.destinationAccountNumber = :accountNumber
            """)
    Page<TransactionEntity> findAccountTransactions(
            @Param("accountNumber") String accountNumber,
            Pageable pageable
    );

    Optional<TransactionEntity> findByIdempotencyKey(String idempotencyKey);

    @Modifying
    @Query("""
        UPDATE TransactionEntity t
        SET t.transactionStatus = :newStatus
        WHERE t.idempotencyKey = :idempotencyKey
        AND t.transactionStatus = :currentStatus
        """)
    int claimFailedTransaction(
            @Param("idempotencyKey") String idempotencyKey,
            @Param("currentStatus") TransactionStatus currentStatus,
            @Param("newStatus") TransactionStatus newStatus
    );

    @Query("""
        SELECT t FROM TransactionEntity t
        WHERE (
            t.sourceAccountNumber = :accountNumber
            OR t.destinationAccountNumber = :accountNumber
        )
        AND (:type IS NULL OR t.transactionType = :type)
        AND (:status IS NULL OR t.transactionStatus = :status)
        AND (:startDate IS NULL OR t.createdAt >= :startDate)
        AND (:endDate IS NULL OR t.createdAt <= :endDate)
        """)
    Page<TransactionEntity> findAccountTransactionsWithFilters(
            @Param("accountNumber") String accountNumber,
            @Param("type") TransactionType type,
            @Param("status") TransactionStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );


}
