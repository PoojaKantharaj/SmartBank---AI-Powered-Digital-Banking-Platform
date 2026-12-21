package com.smartbank.customer.service;

import com.smartbank.customer.Repository.CustomerRepository;
import com.smartbank.customer.Repository.KycDocumentRepository;
import com.smartbank.customer.dto.request.KycDocumentRequest;
import com.smartbank.customer.dto.response.KycDocumentResponse;
import com.smartbank.customer.entity.Customer;
import com.smartbank.customer.entity.KycDocumentEntity;
import com.smartbank.customer.enums.KycDocumentStatus;
import com.smartbank.customer.enums.KycStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KycDocumentServiceImpl implements KycDocumentService {

    private final CustomerRepository customerRepository;
    private final KycDocumentRepository kycDocumentRepository;

    public KycDocumentServiceImpl(
            CustomerRepository customerRepository,
            KycDocumentRepository kycDocumentRepository) {
        this.customerRepository = customerRepository;
        this.kycDocumentRepository = kycDocumentRepository;
    }

    @Override
    @Transactional
    public KycDocumentResponse submitKycDocument(
            Long userId,
            KycDocumentRequest request) {

        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        // Prevent duplicate pending submissions
        boolean alreadyPending =
                kycDocumentRepository
                        .existsByCustomerUserIdAndDocumentTypeAndStatus(
                                userId,
                                request.getDocumentType(),
                                KycDocumentStatus.PENDING
                        );

        if (alreadyPending) {
            throw new IllegalStateException(
                    "A document of this type is already pending review"
            );
        }

        // Prevent resubmission of an already verified document
        boolean alreadyVerified =
                kycDocumentRepository
                        .existsByCustomerUserIdAndDocumentTypeAndStatus(
                                userId,
                                request.getDocumentType(),
                                KycDocumentStatus.VERIFIED
                        );

        if (alreadyVerified) {
            throw new IllegalStateException(
                    "This document has already been verified"
            );
        }

        KycDocumentEntity document = KycDocumentEntity.builder()
                .customer(customer)
                .documentType(request.getDocumentType())
                .documentReference(request.getDocumentReference())
                .status(KycDocumentStatus.PENDING)
                .build();

        KycDocumentEntity savedDocument =
                kycDocumentRepository.save(document);

        return mapToResponse(savedDocument);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KycDocumentResponse> getPendingKycDocuments() {

        List<KycDocumentEntity> documents =
                kycDocumentRepository.findByStatus(KycDocumentStatus.PENDING);

        return documents.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public KycDocumentResponse approveKycDocument(
            Long documentId,
            Long adminUserId) {

        KycDocumentEntity document = kycDocumentRepository.findById(documentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("KYC document not found"));

        Customer customer = document.getCustomer();

        if (document.getStatus() != KycDocumentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending documents can be approved");
        }


        switch (document.getDocumentType()) {

            case "PAN" -> customer.setPanVerified(true);

            case "AADHAAR" -> customer.setAadhaarVerified(true);

            default -> throw new IllegalArgumentException(
                    "Unsupported document type");
        }

        document.setStatus(KycDocumentStatus.VERIFIED);
        document.setReviewedBy(adminUserId);
        document.setReviewedAt(LocalDateTime.now());

        if (customer.isPanVerified() && customer.isAadhaarVerified()) {

            customer.setKycStatus(KycStatus.VERIFIED);
            customer.setKycVerifiedAt(LocalDateTime.now());

        } else {
            customer.setKycStatus(KycStatus.PENDING);
            customer.setKycVerifiedAt(null);
        }

        KycDocumentEntity savedDocument =
                kycDocumentRepository.save(document);

        return mapToResponse(savedDocument);
    }

    @Override
    @Transactional
    public KycDocumentResponse rejectKycDocument(
            Long documentId,
            Long adminUserId,
            String rejectionReason) {

        KycDocumentEntity document = kycDocumentRepository.findById(documentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("KYC document not found"));

        if (document.getStatus() != KycDocumentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending documents can be rejected");
        }

        Customer customer = document.getCustomer();

        document.setStatus(KycDocumentStatus.REJECTED);
        document.setReviewedBy(adminUserId);
        document.setReviewedAt(LocalDateTime.now());
        document.setRejectionReason(rejectionReason);


        KycDocumentEntity savedDocument =
                kycDocumentRepository.save(document);

        return mapToResponse(savedDocument);
    }

    private KycDocumentResponse mapToResponse(
            KycDocumentEntity document) {

        return KycDocumentResponse.builder()
                .documentId(document.getDocumentId())
                .customerId(document.getCustomer().getCustomerId())
                .documentType(document.getDocumentType())
                .status(document.getStatus())
                .submittedAt(document.getSubmittedAt())
                .reviewedAt(document.getReviewedAt())
                .rejectionReason(document.getRejectionReason())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<KycDocumentResponse> getMyKycDocuments(Long userId) {

        List<KycDocumentEntity> documents =
                kycDocumentRepository.findByCustomerUserId(userId);

        return documents.stream()
                .map(this::mapToResponse)
                .toList();
    }

}