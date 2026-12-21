package com.smartbank.account.service;

import com.smartbank.account.dto.request.AccountBalanceUpdateRequest;
import com.smartbank.account.dto.request.AccountCreateRequest;
import com.smartbank.account.dto.request.AccountStatusUpdateRequest;
import com.smartbank.account.dto.response.AccountBalanceResponse;
import com.smartbank.account.dto.response.AccountResponse;
import com.smartbank.account.dto.response.CustomerResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AccountService {

    CustomerResponse validateCustomerEligibility(Long userId);

    AccountResponse createAccount(Long userId,
            AccountCreateRequest request);

    List<AccountResponse> getAccountsByCustomer(Long userId);

    Page<AccountResponse> getAllAccounts(Pageable pageable);

    AccountResponse updateAccountStatus(Long accountId,AccountStatusUpdateRequest request);

    AccountResponse getAccountById(Long accountId);

    AccountBalanceResponse deposit(String accountNumber,
                                   AccountBalanceUpdateRequest request, String idempotencyKey);

    AccountBalanceResponse withdraw(String accountNumber,
                                    AccountBalanceUpdateRequest request, String idempotencyKey);

    void transfer(String sourceAccountNumber, String destinationAccountNumber,
                  AccountBalanceUpdateRequest request, String idempotencyKey);

    boolean isAccountOwnedByUser(String accountNumber, Long userId);
}
