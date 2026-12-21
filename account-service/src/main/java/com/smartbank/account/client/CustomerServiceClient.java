package com.smartbank.account.client;

import com.smartbank.account.dto.response.CustomerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service")
public interface CustomerServiceClient {

    @GetMapping("/api/customers/internal/{userId}")
    CustomerResponse getCustomerByUserId(
            @PathVariable("userId") Long userId);
}
