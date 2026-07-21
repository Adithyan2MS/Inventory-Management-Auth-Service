package com.InventoryManagement.auth.exception;

import lombok.Getter;

@Getter
public class InvalidCredentialsException extends RuntimeException {

    private final String errorCode;

    public InvalidCredentialsException(String message) {

        super(message);
        this.errorCode = "INVALID_CREDENTIALS";
    }
}