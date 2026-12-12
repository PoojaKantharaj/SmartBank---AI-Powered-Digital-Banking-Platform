package com.smartbank.auth.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FieldValidationError {

    private String field;

    private String message;
}
