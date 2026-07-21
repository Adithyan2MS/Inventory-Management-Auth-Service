package com.InventoryManagement.auth.exception;

import lombok.Getter;

@Getter
public class UserAlreadyExistsException extends RuntimeException {

    private final String errorCode;

    public UserAlreadyExistsException(String message) {

        super(message);
        this.errorCode = "USER_ALREADY_EXISTS";
    }
}
