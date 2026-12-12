package com.smartbank.auth.dto.response;

import com.smartbank.auth.enums.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {

    private Long userId;
    private String firstName;
    private String email;
    private Role role;
    private String accessToken;
    private String tokenType;
}
