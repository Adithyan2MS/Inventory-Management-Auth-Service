package com.InventoryManagement.auth.dtos;

import lombok.Builder;

import java.util.List;

@Builder
public record UserResponse(
        Long id,
        String username,
        String email,
        List<String> roles
) { }
