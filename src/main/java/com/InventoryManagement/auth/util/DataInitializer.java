package com.InventoryManagement.auth.util;

import com.InventoryManagement.auth.entity.Role;
import com.InventoryManagement.auth.entity.User;
import com.InventoryManagement.auth.entity.UserRole;
import com.InventoryManagement.auth.repository.RoleRepository;
import com.InventoryManagement.auth.repository.UserRepository;
import com.InventoryManagement.auth.repository.UserRoleRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final UserRoleRepository userRoleRepository;

    @PostConstruct
    public void init() {

        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() ->
                        roleRepository.save(
                                Role.builder()
                                        .name("ROLE_ADMIN")
                                        .description("Admin Role")
                                        .build()
                        ));

        Role customerRole =
                roleRepository.findByName("ROLE_CUSTOMER")
                        .orElseGet(() ->
                                roleRepository.save(
                                        Role.builder()
                                                .name("ROLE_CUSTOMER")
                                                .build()
                                ));

        if(!userRepository.existsByUsername("admin")) {

            User admin = User.builder()
                    .username("admin")
                    .email("admin@inventory.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .build();

            User savedUser = userRepository.save(admin);

            UserRole userRole = UserRole.builder()
                    .user(savedUser)
                    .role(adminRole)
                    .build();

            userRoleRepository.save(userRole);
        }
    }
}
