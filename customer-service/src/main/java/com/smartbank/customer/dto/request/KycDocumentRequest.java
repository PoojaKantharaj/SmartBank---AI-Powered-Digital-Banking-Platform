package com.smartbank.customer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KycDocumentRequest {

    @NotBlank(message = "Document type is required")
    @Pattern(
            regexp = "PAN|AADHAAR",
            message = "Document type must be PAN or AADHAAR"
    )
    private String documentType;

    @NotBlank(message = "Document reference is required")
    private String documentReference;


}