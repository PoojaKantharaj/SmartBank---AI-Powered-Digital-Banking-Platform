
package com.smartbank.customer.controller;

import com.smartbank.customer.dto.request.CustomerRequest;
import com.smartbank.customer.dto.request.CustomerUpdateRequest;
import com.smartbank.customer.dto.response.ApiResponse;
import com.smartbank.customer.dto.response.CustomerResponse;
import com.smartbank.customer.service.CustomerService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping()
    public ApiResponse<CustomerResponse> createCustomer(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CustomerRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        CustomerResponse customerResponse =
                customerService.createCustomer(userId, request);

        return ApiResponse.<CustomerResponse>builder()
                .success(true)
                .message("Customer created successfully")
                .data(customerResponse)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @GetMapping("/userProfile")
    public ApiResponse<CustomerResponse> getMyProfile(
            @AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());

        CustomerResponse customerResponse =
                customerService.getCustomerByUserId(userId);

        return ApiResponse.<CustomerResponse>builder()
                .success(true)
                .message("Customer profile retrieved successfully")
                .data(customerResponse)
                .timestamp(LocalDateTime.now())
                .build();
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomerById(
            @PathVariable Long customerId) {

        CustomerResponse customerResponse =
                customerService.getCustomerById(customerId);

        return ResponseEntity.ok(
                ApiResponse.<CustomerResponse>builder()
                        .success(true)
                        .message("Customer details retrieved successfully")
                        .data(customerResponse)
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @PutMapping("/userProfile")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CustomerUpdateRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        CustomerResponse customerResponse =
                customerService.updateCustomer(userId, request);

       return ResponseEntity.ok(ApiResponse.<CustomerResponse>builder()
                .success(true)
                .message("Customer profile updated successfully")
                .data(customerResponse)
                .timestamp(LocalDateTime.now())
                .build());
    }

    @GetMapping("/internal/{userId}")
    public CustomerResponse getCustomerByUserId(
            @PathVariable Long userId) {

        return customerService.getCustomerByUserId(userId);
    }
}
