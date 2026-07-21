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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public UserResponse register(RegisterRequest request){

        if(userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .isActive(true)
                .build();


        User newUser = userRepository.save(user);

        List<UserRole> userRoles = request.getRoles()
                .stream()
                .distinct()
                .map(roleName -> {

                    Role role = roleRepository.findByName(roleName).orElseThrow(() -> new RoleNotFoundException("Role not found: " + roleName));

                    return UserRole.builder()
                            .user(newUser)
                            .role(role)
                            .build();
                })
                .toList();

        userRoleRepository.saveAll(userRoles);

        UserResponse userResponse = UserResponse.builder()
                .id(newUser.getId())
                .username(newUser.getUsername())
                .email(newUser.getEmail())
                .roles(newUser.getUserRoles()
                        .stream()
                        .map(userRole -> userRole.getRole().getName())
                        .toList()
                ).build();

        return userResponse;
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername()).orElseThrow(
                () -> new UserNotFoundException("User not found")
        );

        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new InvalidCredentialsException("Invalid Credentials");
        }

        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);

        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .expiryDate(
                        LocalDateTime.now().plusDays(7)
                )
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshTokenEntity);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional(readOnly = true)
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {

        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new RefreshTokenNotFoundException("Refresh token not found"));

        if(refreshToken.getRevoked()) {
            throw new RefreshTokenRevokedException("Refresh token revoked");
        }

        if(refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RefreshTokenExpiredException("Refresh token expired");
        }

        User user = refreshToken.getUser();

        String accessToken = jwtUtil.generateAccessToken(user);

        return new RefreshTokenResponse(accessToken);
    }
}
