package com.smartbank.customer.Repository;

import com.smartbank.customer.entity.KycDocumentEntity;
import com.smartbank.customer.enums.KycDocumentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KycDocumentRepository
        extends JpaRepository<KycDocumentEntity, Long> {

    List<KycDocumentEntity> findByCustomerCustomerId(Long customerId);

    List<KycDocumentEntity> findByCustomerUserId(Long userId);

    List<KycDocumentEntity> findByStatus(KycDocumentStatus status);

    boolean existsByCustomerUserIdAndDocumentTypeAndStatus(
            Long userId,
            String documentType,
            KycDocumentStatus status
    );
}
