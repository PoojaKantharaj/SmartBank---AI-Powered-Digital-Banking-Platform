package com.smartbank.customer.service;

import com.smartbank.customer.Repository.CustomerRepository;
import com.smartbank.customer.Repository.CustomerUpdateRequestRepository;
import com.smartbank.customer.dto.request.CustomerUpdateRequest;
import com.smartbank.customer.dto.response.CustomerUpdateRequestResponse;
import com.smartbank.customer.entity.Customer;
import com.smartbank.customer.entity.CustomerUpdateRequestEntity;
import com.smartbank.customer.enums.UpdateRequestStatus;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CustomerUpdateRequestServiceImpl
        implements CustomerUpdateRequestService {

    private final CustomerRepository customerRepository;
    private final CustomerUpdateRequestRepository updateRequestRepository;

    public CustomerUpdateRequestServiceImpl(
            CustomerRepository customerRepository,
            CustomerUpdateRequestRepository updateRequestRepository) {

        this.customerRepository = customerRepository;
        this.updateRequestRepository = updateRequestRepository;
    }

    @Override
    public CustomerUpdateRequestResponse submitUpdateRequest(
            Long userId,
            CustomerUpdateRequest request) {

        // 1. Find customer
        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        // 2. Check whether a pending request already exists
        boolean pendingRequestExists =
                updateRequestRepository.existsByCustomerUserIdAndStatus(
                        userId,
                        UpdateRequestStatus.PENDING
                );

        if (pendingRequestExists) {
            throw new IllegalStateException(
                    "You already have a pending profile update request"
            );
        }

        if (isBlank(request.getFirstName())
                && isBlank(request.getLastName())
                && isBlank(request.getAddress()) && isBlank(request.getPhoneNumber())) {

            throw new IllegalArgumentException(
                    "At least one field must be provided for update"
            );
        }

        // 4. Create update request
        CustomerUpdateRequestEntity updateRequest =
                new CustomerUpdateRequestEntity();

        updateRequest.setCustomer(customer);
        updateRequest.setRequestedFirstName(request.getFirstName());
        updateRequest.setRequestedLastName(request.getLastName());
        updateRequest.setRequestedAddress(request.getAddress());
        CustomerUpdateRequestEntity savedRequest = updateRequestRepository.save(updateRequest);
        return CustomerUpdateRequestResponse.builder()
                .requestId(savedRequest.getRequestId())
                .customerId(savedRequest.getCustomer().getCustomerId())
                .requestedFirstName(savedRequest.getRequestedFirstName())
                .requestedLastName(savedRequest.getRequestedLastName())
                .requestedAddress(savedRequest.getRequestedAddress())
                .status(savedRequest.getStatus())
                .createdAt(savedRequest.getCreatedAt())
                .build();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    @Override
    public List<CustomerUpdateRequestResponse> getPendingUpdateRequests() {

        List<CustomerUpdateRequestEntity> requests =
                updateRequestRepository.findByStatus(UpdateRequestStatus.PENDING);

        return requests.stream().map(request -> CustomerUpdateRequestResponse.builder()
                        .requestId(request.getRequestId())
                        .customerId(request.getCustomer().getCustomerId())
                        .requestedFirstName(request.getRequestedFirstName())
                        .requestedLastName(request.getRequestedLastName())
                        .requestedAddress(request.getRequestedAddress())
                        .status(request.getStatus())
                        .createdAt(request.getCreatedAt())
                        .build()).toList();
    }

    @Override
    @Transactional
    public CustomerUpdateRequestResponse approveUpdateRequest(
            Long requestId,
            Long adminUserId) {

        CustomerUpdateRequestEntity request =
                updateRequestRepository.findById(requestId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Update request not found"));

        if (request.getStatus() != UpdateRequestStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending requests can be approved");
        }

        Customer customer = request.getCustomer();

        if (request.getRequestedFirstName() != null) {
            customer.setFirstName(request.getRequestedFirstName());
        }

        if (request.getRequestedLastName() != null) {
            customer.setLastName(request.getRequestedLastName());
        }

        if (request.getRequestedAddress() != null) {
            customer.setAddress(request.getRequestedAddress());
        }

        request.setStatus(UpdateRequestStatus.APPROVED);
        request.setReviewedBy(adminUserId);
        request.setReviewedAt(LocalDateTime.now());

        CustomerUpdateRequestEntity savedRequest =
                updateRequestRepository.save(request);

        return CustomerUpdateRequestResponse.builder()
                .requestId(savedRequest.getRequestId())
                .customerId(customer.getCustomerId())
                .requestedFirstName(savedRequest.getRequestedFirstName())
                .requestedLastName(savedRequest.getRequestedLastName())
                .requestedAddress(savedRequest.getRequestedAddress())
                .status(savedRequest.getStatus())
                .createdAt(savedRequest.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public CustomerUpdateRequestResponse rejectUpdateRequest(
            Long requestId,
            Long adminUserId,
            String rejectionReason) {

        CustomerUpdateRequestEntity request =
                updateRequestRepository.findById(requestId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Update request not found"));

        if (request.getStatus() != UpdateRequestStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending requests can be rejected");
        }

        request.setStatus(UpdateRequestStatus.REJECTED);
        request.setReviewedBy(adminUserId);
        request.setReviewedAt(LocalDateTime.now());
        request.setRejectionReason(rejectionReason);

        CustomerUpdateRequestEntity savedRequest =
                updateRequestRepository.save(request);

        return CustomerUpdateRequestResponse.builder()
                .requestId(savedRequest.getRequestId())
                .customerId(savedRequest.getCustomer().getCustomerId())
                .requestedFirstName(savedRequest.getRequestedFirstName())
                .requestedLastName(savedRequest.getRequestedLastName())
                .requestedAddress(savedRequest.getRequestedAddress())
                .status(savedRequest.getStatus())
                .createdAt(savedRequest.getCreatedAt())
                .build();
    }
}

