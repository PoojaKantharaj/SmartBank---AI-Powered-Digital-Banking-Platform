package com.smartbank.account.dto.request;

import com.smartbank.account.enums.AccountType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountCreateRequest {
    @NotNull(message = "Account type is required")
    private AccountType accountType;
}
