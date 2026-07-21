package com.InventoryManagement.auth.exception;

import lombok.Getter;

@Getter
public class RefreshTokenExpiredException  extends RuntimeException {

    private final String errorCode;

    public RefreshTokenExpiredException(String message) {

        super(message);
        this.errorCode = "REFRESH_TOKEN_EXPIRED";
    }
}
