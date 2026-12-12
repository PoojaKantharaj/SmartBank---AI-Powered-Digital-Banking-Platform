package com.smartbank.auth.dto.response;

import com.smartbank.auth.enums.Role;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class UserProfileResponse {

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String contactNumber;
    private Role role;
    private boolean active;
    private String address;
    private LocalDateTime createdAt;
}
