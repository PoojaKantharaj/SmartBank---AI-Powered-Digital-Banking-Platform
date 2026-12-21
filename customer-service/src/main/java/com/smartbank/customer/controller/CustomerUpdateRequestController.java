package com.smartbank.customer.controller;

import com.smartbank.customer.dto.request.CustomerUpdateRequest;
import com.smartbank.customer.dto.response.ApiResponse;
import com.smartbank.customer.dto.response.CustomerUpdateRequestResponse;
import com.smartbank.customer.service.CustomerUpdateRequestService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/customers/update-requests")
public class CustomerUpdateRequestController {

    private final CustomerUpdateRequestService updateRequestService;

    public CustomerUpdateRequestController(
            CustomerUpdateRequestService updateRequestService) {
        this.updateRequestService = updateRequestService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerUpdateRequestResponse>> submitUpdateRequest(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CustomerUpdateRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        CustomerUpdateRequestResponse response =
                updateRequestService.submitUpdateRequest(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<CustomerUpdateRequestResponse>builder()
                        .success(true)
                        .message("Profile update request submitted successfully")
                        .data(response)
                        .timestamp(LocalDateTime.now())
                        .build());
    }
}