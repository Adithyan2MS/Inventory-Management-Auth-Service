package com.InventoryManagement.auth.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserContext {

    private Long userId;

    private String username;
}
