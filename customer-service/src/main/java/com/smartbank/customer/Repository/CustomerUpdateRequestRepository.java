package com.smartbank.customer.Repository;

import com.smartbank.customer.entity.CustomerUpdateRequestEntity;
import com.smartbank.customer.enums.UpdateRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerUpdateRequestRepository extends JpaRepository<CustomerUpdateRequestEntity, Long> {

    List<CustomerUpdateRequestEntity> findByCustomerUserId(Long userId);

    List<CustomerUpdateRequestEntity> findByStatus(UpdateRequestStatus status);

    boolean existsByCustomerUserIdAndStatus(Long userId, UpdateRequestStatus status);
}
