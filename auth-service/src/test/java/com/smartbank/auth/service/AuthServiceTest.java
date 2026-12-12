package com.smartbank.auth.service;

import com.smartbank.auth.dto.response.UserProfileResponse;
import com.smartbank.auth.dto.response.UserSummaryResponse;
import com.smartbank.auth.entity.User;
import com.smartbank.auth.enums.Role;
import com.smartbank.auth.exception.ResourceNotFoundException;
import com.smartbank.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void getCurrentUserProfile() {

        Long userId = 1L;

        User user = User.builder()
                .userId(userId)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .contactNumber("9876543210")
                .password("encodedPassword")
                .role(Role.CUSTOMER)
                .active(true)
                .address("Bangalore")
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        UserProfileResponse response =
                authService.getCurrentUser(userId);

        // Assert
        assertNotNull(response);
        assertEquals(userId, response.getUserId());
        assertEquals("John", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertEquals("john@example.com", response.getEmail());
        assertEquals(Role.CUSTOMER, response.getRole());
        assertTrue(response.isActive());
    }

    @Test
    void getCurrentUser_WhenUserNotFound() {
        Long userId = 100L;
        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> authService.getCurrentUser(userId));
    }

    @Test
    void getAllUsers_PaginatedUsers() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        User user = User.builder()
                .userId(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .contactNumber("9876543210")
                .role(Role.CUSTOMER)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        Page<User> userPage = new PageImpl<>(
                List.of(user),
                pageable,1);

        when(userRepository.findAll(pageable))
                .thenReturn(userPage);

        Page<UserSummaryResponse> response =
                authService.getAllUsers(pageable);

        // Assert
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getContent().size());
        assertEquals("John", response.getContent().get(0).getFirstName());
        assertEquals("john@example.com", response.getContent().get(0).getEmail());
        assertEquals(Role.CUSTOMER, response.getContent().get(0).getRole());
    }

    @Test
    void updateUserStatus_shouldDeactivateUser() {
        Long userId = 1L;
        User user = User.builder()
                .userId(userId)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .contactNumber("9876543210")
                .role(Role.CUSTOMER)
                .active(true)
                .address("Bangalore")
                .build();

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        authService.updateUserStatus(userId, false);

        // Assert
        assertFalse(user.isActive());
        verify(userRepository).save(user);
    }
}
