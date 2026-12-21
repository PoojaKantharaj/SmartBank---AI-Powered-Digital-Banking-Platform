package com.smartbank.account.service;

import com.smartbank.account.dto.request.AccountBalanceUpdateRequest;
import com.smartbank.account.dto.request.AccountStatusUpdateRequest;
import com.smartbank.account.dto.response.AccountBalanceResponse;
import com.smartbank.account.entity.IdempotencyRecord;
import com.smartbank.account.enums.OperationType;
import com.smartbank.account.exception.IdempotencyConflictException;
import com.smartbank.account.exception.ResourceNotFoundException;
import com.smartbank.account.repository.AccountRepository;
import com.smartbank.account.client.CustomerServiceClient;
import com.smartbank.account.dto.request.AccountCreateRequest;
import com.smartbank.account.dto.response.AccountResponse;
import com.smartbank.account.dto.response.CustomerResponse;
import com.smartbank.account.entity.Account;
import com.smartbank.account.enums.AccountStatus;
import com.smartbank.account.enums.KycStatus;
import com.smartbank.account.repository.IdempotencyRecordRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {

    private final CustomerServiceClient customerServiceClient;
    private final AccountRepository accountRepository;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final IdempotencyRecordRepository idempotencyRecordRepository;

    public AccountServiceImpl(CustomerServiceClient customerServiceClient, AccountRepository accountRepository, IdempotencyRecordRepository idempotencyRecordRepository) {
        this.customerServiceClient = customerServiceClient;
        this.accountRepository = accountRepository;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
    }

    @Override
    public CustomerResponse validateCustomerEligibility(Long userId) {

        CustomerResponse customer =
                customerServiceClient.getCustomerByUserId(userId);

        if (customer.getKycStatus() != KycStatus.VERIFIED) {
            throw new IllegalStateException(
                    "Customer KYC is not verified. Cannot open account."
            );
        }
        return customer;
    }

    @Override
    @Transactional
    public AccountResponse createAccount(
            Long userId,
            AccountCreateRequest request) {

        CustomerResponse customer =
                customerServiceClient.getCustomerByUserId(userId);

        if (customer.getKycStatus() != KycStatus.VERIFIED) {
            throw new IllegalStateException(
                    "Customer KYC is not verified. Cannot open account."
            );
        }

        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .customerId(customer.getCustomerId())
                .accountType(request.getAccountType())
                .balance(BigDecimal.ZERO)
                .currency("INR")
                .status(AccountStatus.ACTIVE)
                .build();

        Account savedAccount = accountRepository.save(account);

        return AccountResponse.builder()
                .accountId(savedAccount.getAccountId())
                .accountNumber(savedAccount.getAccountNumber())
                .customerId(savedAccount.getCustomerId())
                .accountType(savedAccount.getAccountType())
                .balance(savedAccount.getBalance())
                .currency(savedAccount.getCurrency())
                .status(savedAccount.getStatus())
                .createdAt(savedAccount.getCreatedAt())
                .build();
    }

    private String generateAccountNumber() {

        for (int attempt = 0; attempt < 10; attempt++) {

            StringBuilder accountNumber = new StringBuilder();

            // First digit must not be zero
            accountNumber.append(SECURE_RANDOM.nextInt(9) + 1);

            // Generate remaining 15 digits
            for (int i = 1; i < 16; i++) {
                accountNumber.append(SECURE_RANDOM.nextInt(10));
            }

            String generatedNumber = accountNumber.toString();

            if (!accountRepository.existsByAccountNumber(generatedNumber)) {
                return generatedNumber;
            }
        }

        throw new IllegalStateException(
                "Unable to generate a unique account number. Please try again."
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByCustomer(Long userId) {

        CustomerResponse customer =
                customerServiceClient.getCustomerByUserId(userId);

        List<Account> accounts =
                accountRepository.findByCustomerId(customer.getCustomerId());

        return accounts.stream()
                .map(account -> AccountResponse.builder()
                        .accountId(account.getAccountId())
                        .accountNumber(account.getAccountNumber())
                        .customerId(account.getCustomerId())
                        .accountType(account.getAccountType())
                        .balance(account.getBalance())
                        .currency(account.getCurrency())
                        .status(account.getStatus())
                        .createdAt(account.getCreatedAt())
                        .build())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AccountResponse> getAllAccounts(Pageable pageable) {

        return accountRepository.findAll(pageable)
                .map(account -> AccountResponse.builder()
                        .accountId(account.getAccountId())
                        .accountNumber(account.getAccountNumber())
                        .customerId(account.getCustomerId())
                        .accountType(account.getAccountType())
                        .balance(account.getBalance())
                        .currency(account.getCurrency())
                        .status(account.getStatus())
                        .createdAt(account.getCreatedAt())
                        .build());
    }

    @Override
    @Transactional
    public AccountResponse updateAccountStatus(
            Long accountId,
            AccountStatusUpdateRequest request) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found with ID: " + accountId
                        )
                );

        AccountStatus currentStatus = account.getStatus();
        AccountStatus newStatus = request.getStatus();

        if (currentStatus == AccountStatus.CLOSED) {
            throw new IllegalStateException(
                    "Closed accounts cannot be modified."
            );
        }

        if (newStatus == AccountStatus.CLOSED
                && account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException(
                    "Account cannot be closed while it has a positive balance."
            );
        }

        if (currentStatus == newStatus) {
            throw new IllegalStateException(
                    "Account already has the requested status."
            );
        }

        account.setStatus(newStatus);

        Account updatedAccount = accountRepository.save(account);

        return AccountResponse.builder()
                .accountId(updatedAccount.getAccountId())
                .accountNumber(updatedAccount.getAccountNumber())
                .customerId(updatedAccount.getCustomerId())
                .accountType(updatedAccount.getAccountType())
                .balance(updatedAccount.getBalance())
                .currency(updatedAccount.getCurrency())
                .status(updatedAccount.getStatus())
                .createdAt(updatedAccount.getCreatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long accountId) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found with ID: " + accountId
                        )
                );

        return AccountResponse.builder()
                .accountId(account.getAccountId())
                .accountNumber(account.getAccountNumber())
                .customerId(account.getCustomerId())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public AccountBalanceResponse deposit(
            String accountNumber,
            AccountBalanceUpdateRequest request,
            String idempotencyKey) {

        // 1. Acquire pessimistic lock on account
        Account account = accountRepository
                .findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found: " + accountNumber
                        )
                );

        // 2. Validate account status
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Cannot deposit into an inactive account."
            );
        }

        // 3. Validate deposit amount
        BigDecimal amount = request.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Deposit amount must be greater than zero."
            );
        }

        // 4. Generate request fingerprint
        String requestHash = generateRequestHash(
                OperationType.DEPOSIT,
                accountNumber,
                amount
        );

        // 5. Check for an existing idempotency record
        var existingRecord = idempotencyRecordRepository
                .findByIdempotencyKey(idempotencyKey);

        if (existingRecord.isPresent()) {

            IdempotencyRecord record = existingRecord.get();

            if (!record.getRequestHash().equals(requestHash)) {
                throw new IdempotencyConflictException(
                        "Idempotency key has already been used for a different request."
                );
            }

            // Duplicate request: do not deposit again
            return AccountBalanceResponse.builder()
                    .accountNumber(account.getAccountNumber())
                    .availableBalance(account.getBalance())
                    .build();
        }

        // 6. Update account balance
        account.setBalance(account.getBalance().add(amount));

        Account updatedAccount = accountRepository.save(account);

        // 7. Save idempotency record
        IdempotencyRecord idempotencyRecord = IdempotencyRecord.builder()
                .idempotencyKey(idempotencyKey)
                .requestHash(requestHash)
                .operationType(OperationType.DEPOSIT)
                .accountNumber(accountNumber)
                .createdAt(LocalDateTime.now())
                .build();

        idempotencyRecordRepository.save(idempotencyRecord);

        // 8. Return response
        return AccountBalanceResponse.builder()
                .accountNumber(updatedAccount.getAccountNumber())
                .availableBalance(updatedAccount.getBalance())
                .build();
    }

    @Override
    @Transactional
    public AccountBalanceResponse withdraw(
            String accountNumber,
            AccountBalanceUpdateRequest request,
            String idempotencyKey) {

        // 1. Acquire pessimistic lock
        Account account = accountRepository
                .findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found: " + accountNumber
                        )
                );

        // 2. Validate account status
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Cannot withdraw from an inactive account."
            );
        }

        // 3. Validate withdrawal amount
        BigDecimal amount = request.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Withdrawal amount must be greater than zero."
            );
        }

        // 4. Generate request hash
        String requestHash = generateRequestHash(
                OperationType.WITHDRAWAL,
                accountNumber,
                amount
        );

        // 5. Check existing idempotency record
        var existingRecord = idempotencyRecordRepository
                .findByIdempotencyKey(idempotencyKey);

        if (existingRecord.isPresent()) {

            IdempotencyRecord record = existingRecord.get();

            if (!record.getRequestHash().equals(requestHash)) {
                throw new IdempotencyConflictException(
                        "Idempotency key has already been used for a different request."
                );
            }

            // Duplicate request: do not withdraw again
            return AccountBalanceResponse.builder()
                    .accountNumber(account.getAccountNumber())
                    .availableBalance(account.getBalance())
                    .build();
        }

        // 6. Check sufficient balance
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException(
                    "Insufficient account balance."
            );
        }

        // 7. Deduct amount
        account.setBalance(account.getBalance().subtract(amount));

        Account updatedAccount = accountRepository.save(account);

        // 8. Save idempotency record
        IdempotencyRecord idempotencyRecord = IdempotencyRecord.builder()
                .idempotencyKey(idempotencyKey)
                .requestHash(requestHash)
                .operationType(OperationType.WITHDRAWAL)
                .accountNumber(accountNumber)
                .createdAt(LocalDateTime.now())
                .build();

        idempotencyRecordRepository.save(idempotencyRecord);

        // 9. Return response
        return AccountBalanceResponse.builder()
                .accountNumber(updatedAccount.getAccountNumber())
                .availableBalance(updatedAccount.getBalance())
                .build();
    }

    @Override
    @Transactional
    public void transfer(
            String sourceAccountNumber,
            String destinationAccountNumber,
            AccountBalanceUpdateRequest request,
            String idempotencyKey) {

        // 1. Validate source and destination
        if (sourceAccountNumber.equals(destinationAccountNumber)) {
            throw new IllegalArgumentException(
                    "Source and destination accounts cannot be the same."
            );
        }

        // 2. Validate amount
        BigDecimal amount = request.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Transfer amount must be greater than zero."
            );
        }

        // 3. Generate request hash
        String requestHash = generateTransferRequestHash(
                sourceAccountNumber,
                destinationAccountNumber,
                amount
        );

        // 4. Acquire locks in ascending account-number order
        String firstAccountNumber;
        String secondAccountNumber;

        if (sourceAccountNumber.compareTo(destinationAccountNumber) < 0) {
            firstAccountNumber = sourceAccountNumber;
            secondAccountNumber = destinationAccountNumber;
        } else {
            firstAccountNumber = destinationAccountNumber;
            secondAccountNumber = sourceAccountNumber;
        }

        Account firstAccount = accountRepository
                .findByAccountNumberForUpdate(firstAccountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found: " + firstAccountNumber
                ));

        Account secondAccount = accountRepository
                .findByAccountNumberForUpdate(secondAccountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found: " + secondAccountNumber
                ));

        // 5. Check idempotency record
        var existingRecord = idempotencyRecordRepository
                .findByIdempotencyKey(idempotencyKey);

        if (existingRecord.isPresent()) {

            IdempotencyRecord record = existingRecord.get();

            if (!record.getRequestHash().equals(requestHash)) {
                throw new IdempotencyConflictException(
                        "Idempotency key has already been used for a different request."
                );
            }

            // Same request: do not execute transfer again
            return;
        }

        // 6. Identify source and destination accounts
        Account sourceAccount =
                sourceAccountNumber.equals(firstAccountNumber)
                        ? firstAccount
                        : secondAccount;

        Account destinationAccount =
                destinationAccountNumber.equals(firstAccountNumber)
                        ? firstAccount
                        : secondAccount;

        // 7. Validate account statuses
        if (sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Source account is not active."
            );
        }

        if (destinationAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Destination account is not active."
            );
        }

        // 8. Check sufficient balance
        if (sourceAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException(
                    "Insufficient account balance."
            );
        }

        // 9. Perform transfer
        sourceAccount.setBalance(
                sourceAccount.getBalance().subtract(amount)
        );

        destinationAccount.setBalance(
                destinationAccount.getBalance().add(amount)
        );

        // 10. Save both account updates
        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);

        // 11. Save idempotency record
        IdempotencyRecord idempotencyRecord = IdempotencyRecord.builder()
                .idempotencyKey(idempotencyKey)
                .requestHash(requestHash)
                .operationType(OperationType.TRANSFER)
                .accountNumber(sourceAccountNumber)
                .createdAt(LocalDateTime.now())
                .build();

        idempotencyRecordRepository.save(idempotencyRecord);
    }

    private String generateRequestHash(
            OperationType operationType,
            String accountNumber,
            BigDecimal amount) {

        String requestData = operationType + ":"
                + accountNumber + ":"
                + amount.stripTrailingZeros().toPlainString();

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    requestData.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable", e
            );
        }
    }

    private String generateTransferRequestHash(
            String sourceAccountNumber,
            String destinationAccountNumber,
            BigDecimal amount) {

        String requestData = OperationType.TRANSFER + ":"
                + sourceAccountNumber + ":"
                + destinationAccountNumber + ":"
                + amount.stripTrailingZeros().toPlainString();

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    requestData.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable", e
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isAccountOwnedByUser(String accountNumber, Long userId) {

        CustomerResponse customer =
                customerServiceClient.getCustomerByUserId(userId);

        return accountRepository.existsByAccountNumberAndCustomerId(
                accountNumber,
                customer.getCustomerId()
        );
    }

}
