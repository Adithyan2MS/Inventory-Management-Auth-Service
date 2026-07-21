package com.InventoryManagement.auth.service;

import com.InventoryManagement.auth.dtos.*;
import com.InventoryManagement.auth.entity.RefreshToken;
import com.InventoryManagement.auth.entity.Role;
import com.InventoryManagement.auth.entity.User;
import com.InventoryManagement.auth.entity.UserRole;
import com.InventoryManagement.auth.exception.*;
import com.InventoryManagement.auth.repository.RefreshTokenRepository;
import com.InventoryManagement.auth.repository.RoleRepository;
import com.InventoryManagement.auth.repository.UserRepository;
import com.InventoryManagement.auth.repository.UserRoleRepository;
import com.InventoryManagement.auth.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_ShouldCreateUser() {

        RegisterRequest request = RegisterRequest.builder()
                .username("admin")
                .email("admin@test.com")
                .password("password")
                .roles(List.of("ROLE_ADMIN"))
                .build();

        Role role = Role.builder()
                .id(1L)
                .name("ROLE_ADMIN")
                .build();

        User savedUser = User.builder()
                .id(1L)
                .username("admin")
                .email("admin@test.com")
                .password("encodedPassword")
                .isActive(true)
                .build();

        UserRole userRole = UserRole.builder()
                .user(savedUser)
                .role(role)
                .build();

        savedUser.setUserRoles(Set.of(userRole));

        when(userRepository.existsByUsername("admin"))
                .thenReturn(false);

        when(passwordEncoder.encode("password"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        when(roleRepository.findByName("ROLE_ADMIN"))
                .thenReturn(Optional.of(role));

        UserResponse response = authService.register(request);

        assertNotNull(response);

        assertEquals(1L, response.id());
        assertEquals("admin", response.username());
        assertEquals("admin@test.com", response.email());

        assertEquals(1, response.roles().size());
        assertTrue(response.roles().contains("ROLE_ADMIN"));

        verify(userRepository).save(any(User.class));
        verify(userRoleRepository).saveAll(anyList());
        verify(roleRepository).findByName("ROLE_ADMIN");
    }

    @Test
    void register_ShouldThrowException_WhenUsernameExists() {

        RegisterRequest request = RegisterRequest.builder()
                .username("admin")
                .build();

        when(userRepository.existsByUsername("admin"))
                .thenReturn(true);

        assertThrows(
                UserAlreadyExistsException.class,
                () -> authService.register(request)
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    @Test
    void register_ShouldThrowException_WhenRoleNotFound() {

        RegisterRequest request = RegisterRequest.builder()
                .username("admin")
                .email("admin@test.com")
                .password("password")
                .roles(List.of("ROLE_ADMIN"))
                .build();

        when(userRepository.existsByUsername("admin"))
                .thenReturn(false);

        when(roleRepository.findByName("ROLE_ADMIN"))
                .thenReturn(Optional.empty());

        assertThrows(
                RoleNotFoundException.class,
                () -> authService.register(request)
        );

        verify(userRoleRepository, never())
                .saveAll(anyList());
    }

    @Test
    void login_ShouldReturnTokens() {

        LoginRequest request = new LoginRequest("admin", "password");

        User user = User.builder()
                .id(1L)
                .username("admin")
                .password("encoded")
                .build();

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password", "encoded")).thenReturn(true);

        when(jwtUtil.generateAccessToken(user)).thenReturn("access");

        when(jwtUtil.generateRefreshToken(user)).thenReturn("refresh");

        AuthResponse response = authService.login(request);

        assertEquals("access", response.getAccessToken());

        assertEquals("refresh", response.getRefreshToken());
    }

    @Test
    void login_ShouldThrowException_WhenPasswordInvalid() {

        User user = User.builder()
                .username("admin")
                .password("encoded")
                .build();

        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        when(passwordEncoder.matches("wrong", "encoded")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () ->
                    authService.login(
                            LoginRequest.builder()
                                    .username("admin")
                                    .password("wrong")
                                    .build()
                    )
        );
    }

    @Test
    void login_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () ->
                authService.login(
                        LoginRequest.builder()
                                .username("admin")
                                .password("password")
                                .build()
                )
        );
    }

    @Test
    void refreshToken_ShouldGenerateNewAccessToken() {

        User user = User.builder()
                .id(1L)
                .username("admin")
                .build();

        RefreshToken refreshToken = RefreshToken.builder()
                .token("refresh")
                .user(user)
                .revoked(false)
                .expiryDate(LocalDateTime.now().plusDays(7))
                .build();

        when(refreshTokenRepository.findByToken("refresh")).thenReturn(Optional.of(refreshToken));

        when(jwtUtil.generateAccessToken(user)).thenReturn("new-access");

        RefreshTokenResponse response = authService.refreshToken(new RefreshTokenRequest("refresh"));

        assertEquals("new-access", response.getAccessToken());
    }

    @Test
    void refreshToken_ShouldThrowException_WhenExpired() {

        RefreshToken refreshToken = RefreshToken.builder()
                .token("refresh")
                .revoked(false)
                .expiryDate(LocalDateTime.now().minusDays(1))
                .build();

        when(refreshTokenRepository.findByToken("refresh")).thenReturn(Optional.of(refreshToken));

        assertThrows(RefreshTokenExpiredException.class, () -> authService.refreshToken(new RefreshTokenRequest("refresh")));
    }

    @Test
    void refreshToken_ShouldThrowException_WhenRevoked() {

        RefreshToken refreshToken =
                RefreshToken.builder()
                        .token("refresh")
                        .revoked(true)
                        .build();

        when(refreshTokenRepository
                .findByToken("refresh"))
                .thenReturn(Optional.of(refreshToken));

        assertThrows(
                RefreshTokenRevokedException.class,
                () -> authService.refreshToken(new RefreshTokenRequest("refresh"))
        );
    }
}
