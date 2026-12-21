package com.smartbank.transaction.client.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountOwnershipResponse {

    private String accountNumber;
    private Long customerId;
    private boolean owned;

}
