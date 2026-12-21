package com.smartbank.transaction.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class TransactionInProgressException extends RuntimeException {

    public TransactionInProgressException(String message) {
        super(message);
    }
}
