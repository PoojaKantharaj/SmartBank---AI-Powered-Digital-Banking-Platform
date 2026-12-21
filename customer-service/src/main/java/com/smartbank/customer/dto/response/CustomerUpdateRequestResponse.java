package com.smartbank.customer.dto.response;

import com.smartbank.customer.enums.UpdateRequestStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Builder
public class CustomerUpdateRequestResponse {
    private Long requestId;
    private Long customerId;
    private String requestedFirstName;
    private String requestedLastName;
    private String requestedAddress;
    private UpdateRequestStatus status;
    private LocalDateTime createdAt;
}
