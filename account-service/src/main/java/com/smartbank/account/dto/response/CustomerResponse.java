package com.smartbank.account.dto.response;

import com.smartbank.account.enums.KycStatus;
import lombok.*;

@Getter
@Setter
public class CustomerResponse {

    private Long customerId;
    private Long userId;
    private String firstName;
    private String lastName;
    private KycStatus kycStatus;
}

