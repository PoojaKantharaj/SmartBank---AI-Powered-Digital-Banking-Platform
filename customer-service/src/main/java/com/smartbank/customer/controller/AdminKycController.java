package com.smartbank.customer.controller;

import com.smartbank.customer.dto.request.RejectKycDocumentRequest;
import com.smartbank.customer.dto.response.ApiResponse;
import com.smartbank.customer.dto.response.KycDocumentResponse;
import com.smartbank.customer.entity.KycDocumentEntity;
import com.smartbank.customer.service.KycDocumentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/kyc")
@PreAuthorize("hasRole('ADMIN')")
public class AdminKycController {

    private final KycDocumentService kycDocumentService;

    public AdminKycController(KycDocumentService kycDocumentService) {
        this.kycDocumentService = kycDocumentService;
    }

    // Admin views pending KYC documents
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<KycDocumentResponse>>> getPendingKycDocuments() {

        List<KycDocumentResponse> response =
                kycDocumentService.getPendingKycDocuments();

        return ResponseEntity.ok( ApiResponse.<List<KycDocumentResponse>>builder()
                .success(true)
                .message("pending requests retrieved successfully")
                .data(response)
                .build());
    }

    // Admin approves a KYC document
    @PutMapping("/{documentId}/approve")
    public ResponseEntity<ApiResponse<KycDocumentResponse>> approveKycDocument(
            @PathVariable Long documentId,
            @AuthenticationPrincipal Jwt jwt) {

        Long adminUserId = Long.parseLong(jwt.getSubject());

        KycDocumentResponse response =
                kycDocumentService.approveKycDocument(documentId, adminUserId);

        return ResponseEntity.ok(ApiResponse.<KycDocumentResponse>builder()
                .success(true)
                .message("KYC document approved successfully")
                .data(response)
                .build());
    }

    // Admin rejects a KYC document
    @PutMapping("/{documentId}/reject")
    public ResponseEntity<ApiResponse<KycDocumentResponse>> rejectKycDocument(
            @PathVariable Long documentId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody RejectKycDocumentRequest request) {

        Long adminUserId = Long.parseLong(jwt.getSubject());

        KycDocumentResponse response =
                kycDocumentService.rejectKycDocument(
                        documentId,
                        adminUserId,
                        request.getRejectionReason()
                );

        return ResponseEntity.ok(ApiResponse.<KycDocumentResponse>builder()
                .success(true)
                .message("KYC rejected")
                .data(response)
                .build());
    }
}