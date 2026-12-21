package com.smartbank.account.service;

import com.smartbank.account.entity.IdempotencyRecord;
import com.smartbank.account.enums.IdempotencyStatus;
import com.smartbank.account.enums.OperationType;
import com.smartbank.account.repository.IdempotencyRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final IdempotencyRecordRepository idempotencyRecordRepository;

    public String generateRequestHash(
            OperationType operationType,
            String accountNumber,
            String amount) {

        String requestData =
                operationType + ":" + accountNumber + ":" + amount;

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    requestData.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }
}