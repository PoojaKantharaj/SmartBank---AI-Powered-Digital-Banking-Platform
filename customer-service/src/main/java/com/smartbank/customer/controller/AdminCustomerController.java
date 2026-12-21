package com.smartbank.customer.controller;

import com.smartbank.customer.dto.request.RejectUpdateRequest;
import com.smartbank.customer.dto.response.ApiResponse;
import com.smartbank.customer.dto.response.CustomerUpdateRequestResponse;
import com.smartbank.customer.service.CustomerUpdateRequestService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/approval-request")
public class AdminCustomerController {

    private final CustomerUpdateRequestService updateRequestService;

    public AdminCustomerController(
            CustomerUpdateRequestService updateRequestService) {
        this.updateRequestService = updateRequestService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<CustomerUpdateRequestResponse>>>
    getPendingUpdateRequests() {

        List<CustomerUpdateRequestResponse> requests =
                updateRequestService.getPendingUpdateRequests();

        return ResponseEntity.ok(
                ApiResponse.<List<CustomerUpdateRequestResponse>>builder()
                        .success(true)
                        .message("Pending customer update requests retrieved successfully")
                        .data(requests)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{requestId}/approve")
    public ResponseEntity<ApiResponse<CustomerUpdateRequestResponse>>
    approveUpdateRequest(
            @PathVariable Long requestId,
            @AuthenticationPrincipal Jwt jwt) {

        Long adminUserId = Long.valueOf(jwt.getSubject());

        CustomerUpdateRequestResponse response =
                updateRequestService.approveUpdateRequest(
                        requestId, adminUserId);

        return ResponseEntity.ok(
                ApiResponse.<CustomerUpdateRequestResponse>builder()
                        .success(true)
                        .message("Customer update request approved successfully")
                        .data(response)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{requestId}/reject")
    public ResponseEntity<ApiResponse<CustomerUpdateRequestResponse>>
    rejectUpdateRequest(
            @PathVariable Long requestId,
            @Valid @RequestBody RejectUpdateRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Long adminUserId = Long.valueOf(jwt.getSubject());

        CustomerUpdateRequestResponse response =
                updateRequestService.rejectUpdateRequest(
                        requestId,
                        adminUserId,
                        request.getRejectionReason()
                );

        return ResponseEntity.ok(
                ApiResponse.<CustomerUpdateRequestResponse>builder()
                        .success(true)
                        .message("Customer update request rejected successfully")
                        .data(response)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }
}