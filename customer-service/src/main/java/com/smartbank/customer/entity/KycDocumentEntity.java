package com.smartbank.customer.entity;

import com.smartbank.customer.enums.KycDocumentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "kyc_documents")
@Getter
@Builder
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class KycDocumentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long documentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private String documentType;

    @Column(nullable = false)
    private String documentReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KycDocumentStatus status = KycDocumentStatus.PENDING;

    private Long reviewedBy;

    private LocalDateTime reviewedAt;

    private String rejectionReason;

    @Column(nullable = false)
    private LocalDateTime submittedAt;

    @PrePersist
    public void onCreate() {
        submittedAt = LocalDateTime.now();
    }
}
