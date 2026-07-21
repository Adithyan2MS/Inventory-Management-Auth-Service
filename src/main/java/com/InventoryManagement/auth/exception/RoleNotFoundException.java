package com.InventoryManagement.auth.exception;

import lombok.Getter;

@Getter
public class RoleNotFoundException extends RuntimeException {

    private final String errorCode;

    public RoleNotFoundException(String message) {

        super(message);
        this.errorCode = "ROLE_NOT_FOUND";
    }
}
