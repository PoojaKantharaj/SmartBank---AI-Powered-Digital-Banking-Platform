package com.smartbank.customer.dto.response;

import com.smartbank.customer.enums.KycStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {

    private Long customerId;
    private Long userId;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String phoneNumber;
    private String address;

    private String maskedPanNumber;
    private boolean panVerified;

    private String maskedAadhaarNumber;
    private boolean aadhaarVerified;

    private KycStatus kycStatus;
    private LocalDateTime createdAt;
}
