package com.smartbank.transaction.util;


import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class RequestHashUtil {

    public static String generateHash(String requestData) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    requestData.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm not available", ex);
        }
    }

    public static String generateTransactionHash(
            String transactionType,
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount,
            String description) {

        String requestData = String.join("|",
                transactionType,
                sourceAccountNumber == null ? "" : sourceAccountNumber,
                destinationAccountNumber == null ? "" : destinationAccountNumber,
                amount.stripTrailingZeros().toPlainString(),
                description == null ? "" : description
        );

        return generateHash(requestData);
    }
}
