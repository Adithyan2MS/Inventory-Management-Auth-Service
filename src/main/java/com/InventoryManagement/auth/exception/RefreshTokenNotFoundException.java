package com.InventoryManagement.auth.exception;

import lombok.Getter;

@Getter
public class RefreshTokenNotFoundException extends RuntimeException {

    private final String errorCode;

    public RefreshTokenNotFoundException(String message) {

        super(message);
        this.errorCode = "REFRESH_TOKEN_NOT_FOUND";
    }
}
