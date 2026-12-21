package com.smartbank.customer.dto.response;

import com.smartbank.customer.enums.KycDocumentStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class KycDocumentResponse {

    private Long documentId;
    private Long customerId;
    private String documentType;
    private KycDocumentStatus status;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
    private String rejectionReason;
}