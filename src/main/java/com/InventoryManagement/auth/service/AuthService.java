package com.InventoryManagement.auth.service;

import com.InventoryManagement.auth.dtos.*;
import com.InventoryManagement.auth.entity.RefreshToken;
import com.InventoryManagement.auth.entity.Role;
import com.InventoryManagement.auth.entity.User;
import com.InventoryManagement.auth.entity.UserRole;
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

    public User register(RegisterRequest request){

        if(userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER").orElseThrow(
                () -> new RuntimeException("Role not found")
        );

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .isActive(true)
                .build();


        User newUser = userRepository.save(user);

        UserRole userRole = UserRole.builder()
                .user(user)
                .role(customerRole)
                .build();

        userRoleRepository.save(userRole);

        return newUser;
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername()).orElseThrow(
                () -> new RuntimeException("Invalid Credentials")
        );

        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new RuntimeException("Invalid Credentials");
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
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if(refreshToken.getRevoked()) {
            throw new RuntimeException("Refresh token revoked");
        }

        if(refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Refresh token expired");
        }

        User user = refreshToken.getUser();

        String accessToken = jwtUtil.generateAccessToken(user);

        return new RefreshTokenResponse(accessToken);
    }
}
