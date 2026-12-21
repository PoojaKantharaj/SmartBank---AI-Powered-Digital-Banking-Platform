package com.smartbank.customer.entity;

import com.smartbank.customer.enums.UpdateRequestStatus;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "customer_update_requests")
@Getter
@Setter
public class CustomerUpdateRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    private String requestedFirstName;

    private String requestedLastName;

    private String requestedAddress;

    @Enumerated(EnumType.STRING)
    private UpdateRequestStatus status;

    private Long reviewedBy;

    private LocalDateTime reviewedAt;

    private String rejectionReason;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.status = UpdateRequestStatus.PENDING;
    }

}

