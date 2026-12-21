package com.smartbank.customer.service;

import com.smartbank.customer.Repository.CustomerRepository;
import com.smartbank.customer.dto.request.CustomerRequest;
import com.smartbank.customer.dto.request.CustomerUpdateRequest;
import com.smartbank.customer.dto.response.CustomerResponse;
import com.smartbank.customer.entity.Customer;
import com.smartbank.customer.enums.KycStatus;
import com.smartbank.customer.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerServiceImpl implements CustomerService{
    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public CustomerResponse createCustomer(
            Long userId,
            CustomerRequest request) {

        if (customerRepository.existsByUserId(userId)) {
            throw new IllegalArgumentException(
                    "Customer profile already exists for this user");
        }

        if (customerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new IllegalArgumentException(
                    "Phone number already registered");
        }

        if (customerRepository.existsByPanNumber(request.getPanNumber())) {
            throw new IllegalArgumentException("PAN number already registered");
        }

        Customer customer = new Customer();
        customer.setUserId(userId);
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setDateOfBirth(request.getDateOfBirth());
        customer.setPhoneNumber(request.getPhoneNumber());
        customer.setAddress(request.getAddress());
        customer.setPanNumber(request.getPanNumber());
        customer.setAadhaarNumber(request.getAadhaarNumber());

        customer.setKycStatus(KycStatus.PENDING);
        customer.setPanVerified(false);
        customer.setAadhaarVerified(false);

        Customer savedCustomer = customerRepository.save(customer);

        return mapToResponse(savedCustomer);
    }

    @Override
    public CustomerResponse getCustomerById(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer not found"));

        return mapToResponse(customer);
    }

    @Override
    public CustomerResponse getCustomerByUserId(Long userId) {
        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer profile not found"));

        return mapToResponse(customer);
    }

    @Override
    public CustomerResponse updateCustomer(
            Long userId,
            CustomerUpdateRequest request) {

        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer profile not found"));

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setPhoneNumber(request.getPhoneNumber());
        customer.setAddress(request.getAddress());

        Customer updatedCustomer = customerRepository.save(customer);

        return mapToResponse(updatedCustomer);
    }

    private CustomerResponse mapToResponse(Customer customer) {
        return CustomerResponse.builder()
                .customerId(customer.getCustomerId())
                .userId(customer.getUserId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .dateOfBirth(customer.getDateOfBirth())
                .phoneNumber(customer.getPhoneNumber())
                .address(customer.getAddress())
                .maskedPanNumber(maskPan(customer.getPanNumber()))
                .panVerified(customer.isPanVerified())
                .maskedAadhaarNumber(maskAadhaar(customer.getAadhaarNumber()))
                .aadhaarVerified(customer.isAadhaarVerified())
                .kycStatus(customer.getKycStatus())
                .createdAt(customer.getCreatedAt())
                .build();
    }

    private String maskPan(String pan) {
        if (pan == null || pan.length() != 10) {
            return null;
        }
        return "*****" + pan.substring(5);
    }

    private String maskAadhaar(String aadhaar) {
        if (aadhaar == null || aadhaar.length() != 12) {
            return null;
        }
        return "XXXX XXXX " + aadhaar.substring(8);
    }


}
