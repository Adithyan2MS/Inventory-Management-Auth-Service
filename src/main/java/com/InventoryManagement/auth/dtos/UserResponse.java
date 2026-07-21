package com.InventoryManagement.auth.dtos;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Builder
public record UserResponse(
        Long id,
        String username,
        String email,
        List<String> roles
) { }
