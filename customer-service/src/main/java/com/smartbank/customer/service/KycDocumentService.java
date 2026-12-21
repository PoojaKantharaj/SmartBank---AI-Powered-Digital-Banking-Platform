package com.smartbank.customer.service;

import com.smartbank.customer.dto.request.KycDocumentRequest;
import com.smartbank.customer.dto.response.KycDocumentResponse;

import java.util.List;

public interface KycDocumentService {

    // Customer submits a KYC document
    KycDocumentResponse submitKycDocument(
            Long userId,
            KycDocumentRequest request
    );

    // Customer views their own submitted documents
    List<KycDocumentResponse> getMyKycDocuments(Long userId);

    // Admin views pending document submissions
    List<KycDocumentResponse> getPendingKycDocuments();

    // Admin approves a document
    KycDocumentResponse approveKycDocument(
            Long documentId,
            Long adminUserId
    );

    // Admin rejects a document
    KycDocumentResponse rejectKycDocument(
            Long documentId,
            Long adminUserId,
            String rejectionReason
    );
}