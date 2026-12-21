    package com.smartbank.account.controller;


    import com.smartbank.account.dto.request.AccountCreateRequest;
    import com.smartbank.account.dto.response.AccountResponse;
    import com.smartbank.account.dto.response.ApiResponse;
    import com.smartbank.account.dto.response.CustomerResponse;
    import com.smartbank.account.service.AccountService;
    import jakarta.validation.Valid;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.access.prepost.PreAuthorize;
    import org.springframework.security.core.annotation.AuthenticationPrincipal;
    import org.springframework.security.oauth2.jwt.Jwt;
    import org.springframework.web.bind.annotation.*;

    import java.time.LocalDateTime;
    import java.util.List;

    @RestController
    @RequestMapping("/api/accounts")
    public class AccountController {

        private final AccountService accountService;

        public AccountController(AccountService accountService) {
            this.accountService = accountService;
        }

        @PreAuthorize("hasRole('CUSTOMER')")
        @GetMapping("/validate-customer")
        public ResponseEntity<ApiResponse<CustomerResponse>> validateCustomer(
                @AuthenticationPrincipal Jwt jwt) {

            Long userId = Long.valueOf(jwt.getSubject());

            CustomerResponse response =
                    accountService.validateCustomerEligibility(userId);

            return ResponseEntity.ok(
                    ApiResponse.<CustomerResponse>builder()
                            .success(true)
                            .message("Customer is eligible to open an account.")
                            .data(response)
                            .timestamp(LocalDateTime.now())
                            .build()
            );
        }

        @PreAuthorize("hasRole('CUSTOMER')")
        @PostMapping
        public ResponseEntity<ApiResponse<AccountResponse>> createAccount(
                @AuthenticationPrincipal Jwt jwt,
                @Valid @RequestBody AccountCreateRequest request) {

            Long userId = Long.valueOf(jwt.getSubject());

            AccountResponse response =
                    accountService.createAccount(userId, request);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    ApiResponse.<AccountResponse>builder()
                            .success(true)
                            .message("Bank account created successfully.")
                            .data(response)
                            .timestamp(LocalDateTime.now())
                            .build()
            );
        }

        @PreAuthorize("hasRole('CUSTOMER')")
        @GetMapping
        public ResponseEntity<ApiResponse<List<AccountResponse>>> getAccountsByCustomer(
                @AuthenticationPrincipal Jwt jwt) {

            Long userId = Long.valueOf(jwt.getSubject());

            List<AccountResponse> response =
                    accountService.getAccountsByCustomer(userId);

            return ResponseEntity.ok(
                    ApiResponse.<List<AccountResponse>>builder()
                            .success(true)
                            .message("Customer accounts retrieved successfully.")
                            .data(response)
                            .timestamp(LocalDateTime.now())
                            .build()
            );
        }
    }
