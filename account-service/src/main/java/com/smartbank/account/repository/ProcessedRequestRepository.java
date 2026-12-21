package com.smartbank.account.repository;

import com.smartbank.account.entity.ProcessedRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProcessedRequestRepository
        extends JpaRepository<ProcessedRequest, Long> {

    Optional<ProcessedRequest> findByIdempotencyKey(String idempotencyKey);
}