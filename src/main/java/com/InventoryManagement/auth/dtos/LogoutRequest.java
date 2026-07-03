package com.InventoryManagement.auth.dtos;

import lombok.Data;

@Data
public class LogoutRequest {

    private String refreshToken;

}
