package com.smartbank.auth.service;

import com.smartbank.auth.dto.request.LoginRequest;
import com.smartbank.auth.dto.request.RegisterRequest;
import com.smartbank.auth.dto.response.LoginResponse;
import com.smartbank.auth.dto.response.RegisterResponse;
import com.smartbank.auth.dto.response.UserProfileResponse;
import com.smartbank.auth.dto.response.UserSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    UserProfileResponse getCurrentUser(Long userId);

    Page<UserSummaryResponse> getAllUsers(Pageable pageable);

    void updateUserStatus(Long userId, Boolean active);
}
