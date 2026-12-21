package com.smartbank.transaction.dto.response;

import com.smartbank.transaction.enums.TransactionStatus;
import com.smartbank.transaction.enums.TransactionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {

    private Long transactionId;

    private String referenceNumber;

    private String sourceAccountNumber;

    private String destinationAccountNumber;

    private BigDecimal amount;

    private TransactionType transactionType;

    private TransactionStatus transactionStatus;

    private String description;

    private LocalDateTime createdAt;
}
