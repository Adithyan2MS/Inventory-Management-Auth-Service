package com.InventoryManagement.auth.util;

import com.InventoryManagement.auth.dtos.UserContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AppContext {

    public UserContext getCurrentUser() {

        return (UserContext) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public Long getUserId() {
        return getCurrentUser().getUserId();
    }

    public String getUsername() {
        return getCurrentUser().getUsername();
    }
}
