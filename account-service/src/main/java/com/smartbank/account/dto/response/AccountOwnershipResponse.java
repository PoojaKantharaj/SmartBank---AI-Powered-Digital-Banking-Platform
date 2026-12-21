package com.smartbank.account.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountOwnershipResponse {

    private String accountNumber;
    private Long customerId;
    private boolean owned;
}
