package com.InventoryManagement.auth.exception;

import lombok.Getter;

@Getter
public class RefreshTokenRevokedException extends RuntimeException {

    private final String errorCode;

    public RefreshTokenRevokedException(String message) {

        super(message);
        this.errorCode = "REFRESH_TOKEN_REVOKED";
    }
}
