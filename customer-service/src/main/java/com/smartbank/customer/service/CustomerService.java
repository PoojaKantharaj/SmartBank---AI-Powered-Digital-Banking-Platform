package com.smartbank.customer.service;

import com.smartbank.customer.dto.request.CustomerRequest;
import com.smartbank.customer.dto.request.CustomerUpdateRequest;
import com.smartbank.customer.dto.response.CustomerResponse;
import org.springframework.stereotype.Service;

@Service
public interface CustomerService {

    CustomerResponse createCustomer(Long userId, CustomerRequest request);
    CustomerResponse getCustomerById(Long customerId);
    CustomerResponse getCustomerByUserId(Long userId);
    CustomerResponse updateCustomer(Long userId, CustomerUpdateRequest request);

}
