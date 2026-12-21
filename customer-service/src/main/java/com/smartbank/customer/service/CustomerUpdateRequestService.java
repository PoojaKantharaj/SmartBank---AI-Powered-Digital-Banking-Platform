package com.smartbank.customer.service;

import com.smartbank.customer.dto.request.CustomerUpdateRequest;
import com.smartbank.customer.dto.response.CustomerUpdateRequestResponse;
import com.smartbank.customer.entity.CustomerUpdateRequestEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CustomerUpdateRequestService {

    CustomerUpdateRequestResponse submitUpdateRequest(
            Long userId,
            CustomerUpdateRequest request);
    List<CustomerUpdateRequestResponse> getPendingUpdateRequests();
    CustomerUpdateRequestResponse approveUpdateRequest(Long requestId,Long adminUserId);
    CustomerUpdateRequestResponse rejectUpdateRequest( Long requestId,Long adminUserId,
            String rejectionReason);
}
