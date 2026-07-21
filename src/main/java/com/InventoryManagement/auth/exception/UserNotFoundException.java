package com.InventoryManagement.auth.exception;

import lombok.Getter;

@Getter
public class UserNotFoundException extends RuntimeException {

    private final String errorCode;

    public UserNotFoundException(String message) {

        super(message);
        this.errorCode = "USER_NOT_FOUND";
    }
}
