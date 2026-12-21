package com.smartbank.customer.Repository;

import com.smartbank.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findById(Long userId);

    Optional<Customer> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByPanNumber(String panNumber);
}
