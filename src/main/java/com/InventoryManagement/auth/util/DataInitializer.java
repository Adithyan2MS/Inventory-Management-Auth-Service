package com.InventoryManagement.auth.util;

import com.InventoryManagement.auth.entity.Role;
import com.InventoryManagement.auth.repository.RoleRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;

    @PostConstruct
    public void init() {

        if(roleRepository.count() == 0) {
            roleRepository.save(
                    Role.builder()
                            .name("ROLE_ADMIN")
                            .description("Admin Role")
                            .build()
            );

            roleRepository.save(
                    Role.builder()
                            .name("ROLE_CUSTOMER")
                            .description("Default Customer Role")
                            .build()
            );
        }
    }
}
