package com.smartbank.auth.service;

import com.smartbank.auth.dto.request.LoginRequest;
import com.smartbank.auth.dto.request.RegisterRequest;
import com.smartbank.auth.dto.response.LoginResponse;
import com.smartbank.auth.dto.response.RegisterResponse;
import com.smartbank.auth.dto.response.UserProfileResponse;
import com.smartbank.auth.dto.response.UserSummaryResponse;
import com.smartbank.auth.entity.User;
import com.smartbank.auth.enums.Role;
import com.smartbank.auth.exception.DuplicateResourceException;
import com.smartbank.auth.exception.InactiveAccountException;
import com.smartbank.auth.exception.InvalidCredentialsException;
import com.smartbank.auth.exception.ResourceNotFoundException;
import com.smartbank.auth.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public RegisterResponse register(RegisterRequest request){
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered");
        }
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .active(true)
                .contactNumber(request.getContactNumber())
                .address(request.getAddress())
                .build();

        User savedUser = userRepository.save(user);
        return RegisterResponse.builder()
                .id(savedUser.getUserId())
                .firstName(savedUser.getFirstName())
                .lastName(savedUser.getLastName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .active(savedUser.isActive())
                .contactNumber(request.getContactNumber())
                .address(request.getAddress())
                .build();
    }


    @Override
    public LoginResponse login(LoginRequest request) {

        // Find user using email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException(
                        "Invalid email or password"
                ));

        // Verify password
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        //Check whether account is active
        if (!user.isActive()) {
            throw new InactiveAccountException("User account is inactive");
        }

        // JWT generation
        String token = jwtService.generateToken(user.getUserId(), user.getRole());

        return LoginResponse.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .email(user.getEmail())
                .role(user.getRole())
                .accessToken(token)
                .build();
    }

    public UserProfileResponse getCurrentUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return UserProfileResponse.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .contactNumber(user.getContactNumber())
                .role(user.getRole())
                .active(user.isActive())
                .address(user.getAddress())
                .createdAt(user.getCreatedAt())
                .build();
    }

    @Override
    public Page<UserSummaryResponse> getAllUsers(Pageable pageable) {

        return userRepository.findAll(pageable)
                .map(user -> UserSummaryResponse.builder()
                        .userId(user.getUserId())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .email(user.getEmail())
                        .contactNumber(user.getContactNumber())
                        .role(user.getRole())
                        .active(user.isActive())
                        .createdAt(user.getCreatedAt())
                        .build());
    }

    @Override
    public void updateUserStatus(Long userId, Boolean active) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
        user.setActive(active);
        userRepository.save(user);
    }
}
