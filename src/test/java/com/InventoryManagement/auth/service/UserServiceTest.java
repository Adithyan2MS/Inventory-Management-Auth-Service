package com.InventoryManagement.auth.service;

import com.InventoryManagement.auth.dtos.LogoutRequest;
import com.InventoryManagement.auth.dtos.UserResponse;
import com.InventoryManagement.auth.entity.RefreshToken;
import com.InventoryManagement.auth.entity.Role;
import com.InventoryManagement.auth.entity.User;
import com.InventoryManagement.auth.entity.UserRole;
import com.InventoryManagement.auth.exception.RefreshTokenNotFoundException;
import com.InventoryManagement.auth.exception.UserNotFoundException;
import com.InventoryManagement.auth.repository.RefreshTokenRepository;
import com.InventoryManagement.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void fetchUser_ShouldReturnUserResponse() {

        Role role = Role.builder()
                .id(1L)
                .name("ROLE_ADMIN")
                .build();

        UserRole userRole = UserRole.builder()
                .role(role)
                .build();

        User user = User.builder()
                .id(1L)
                .username("admin")
                .email("admin@test.com")
                .userRoles(Set.of(userRole))
                .build();

        when(userRepository.findByIdWithRoles(1L))
                .thenReturn(Optional.of(user));

        UserResponse response =
                userService.fetchUser(1L);

        assertNotNull(response);

        assertEquals(
                1L,
                response.id()
        );

        assertEquals(
                "admin",
                response.username()
        );

        assertEquals(
                "admin@test.com",
                response.email()
        );

        assertEquals(
                1,
                response.roles().size()
        );

        assertTrue(
                response.roles()
                        .contains("ROLE_ADMIN")
        );
    }

    @Test
    void fetchUser_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByIdWithRoles(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.fetchUser(1L)
        );
    }

    @Test
    void logout_ShouldRevokeRefreshToken() {

        LogoutRequest request =
                LogoutRequest.builder()
                        .refreshToken("refresh-token")
                        .build();

        RefreshToken refreshToken =
                RefreshToken.builder()
                        .token("refresh-token")
                        .revoked(false)
                        .build();

        when(refreshTokenRepository
                .findByToken("refresh-token"))
                .thenReturn(Optional.of(refreshToken));

        userService.logout(request);

        assertTrue(
                refreshToken.getRevoked()
        );

        verify(refreshTokenRepository)
                .save(refreshToken);
    }

    @Test
    void logout_ShouldThrowException_WhenTokenNotFound() {

        LogoutRequest request =
                LogoutRequest.builder()
                        .refreshToken("invalid-token")
                        .build();

        when(refreshTokenRepository
                .findByToken("invalid-token"))
                .thenReturn(Optional.empty());

        assertThrows(
                RefreshTokenNotFoundException.class,
                () -> userService.logout(request)
        );

        verify(refreshTokenRepository, never())
                .save(any());
    }
}
