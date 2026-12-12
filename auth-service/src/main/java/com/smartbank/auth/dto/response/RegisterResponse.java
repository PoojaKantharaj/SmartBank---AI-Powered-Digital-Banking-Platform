package com.smartbank.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.smartbank.auth.enums.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonPropertyOrder({
        "id",
        "firstName",
        "lastName",
        "email",
        "contactNumber",
        "address",
        "role",
        "active"
})
public class RegisterResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
    private boolean active;
    private String contactNumber;
    private String address;
}
