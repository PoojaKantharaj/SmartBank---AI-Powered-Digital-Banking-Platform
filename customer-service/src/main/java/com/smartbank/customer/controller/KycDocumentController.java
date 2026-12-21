package com.smartbank.customer.controller;

import com.smartbank.customer.dto.request.KycDocumentRequest;
import com.smartbank.customer.dto.response.ApiResponse;
import com.smartbank.customer.dto.response.KycDocumentResponse;
import com.smartbank.customer.service.KycDocumentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers/kyc")
public class KycDocumentController {

    private final KycDocumentService kycDocumentService;

    public KycDocumentController(KycDocumentService kycDocumentService) {
        this.kycDocumentService = kycDocumentService;
    }

    // Customer submits a KYC document
    @PostMapping("/documents")
    public ResponseEntity<ApiResponse<KycDocumentResponse>> submitKycDocument(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody KycDocumentRequest request) {

        Long userId = Long.parseLong(jwt.getSubject());

        KycDocumentResponse response =
                kycDocumentService.submitKycDocument(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<KycDocumentResponse>builder()
                        .success(true)
                        .message("KYC document submitted successfully")
                        .data(response)
                        .build());
    }

    // Customer views their submitted KYC documents
    @GetMapping("/documents")
    public ResponseEntity<ApiResponse<List<KycDocumentResponse>>> getMyKycDocuments(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.parseLong(jwt.getSubject());

        List<KycDocumentResponse> response =
                kycDocumentService.getMyKycDocuments(userId);

        return ResponseEntity.ok(
                ApiResponse.<List<KycDocumentResponse>>builder()
                        .success(true)
                        .message("KYC documents retrieved successfully")
                        .data(response)
                        .build());
    }
}