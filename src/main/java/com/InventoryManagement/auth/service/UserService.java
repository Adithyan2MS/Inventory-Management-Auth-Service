package com.InventoryManagement.auth.service;

import com.InventoryManagement.auth.dtos.LogoutRequest;
import com.InventoryManagement.auth.dtos.UserResponse;
import com.InventoryManagement.auth.entity.RefreshToken;
import com.InventoryManagement.auth.entity.User;
import com.InventoryManagement.auth.exception.RefreshTokenNotFoundException;
import com.InventoryManagement.auth.exception.UserNotFoundException;
import com.InventoryManagement.auth.repository.RefreshTokenRepository;
import com.InventoryManagement.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional(readOnly = true)
    public UserResponse fetchUser(Long id){
        User user = userRepository.findByIdWithRoles(id).orElseThrow(() -> new UserNotFoundException("User not found"));

        UserResponse userResponse = UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getUserRoles()
                        .stream()
                        .map(userRole -> userRole.getRole().getName())
                        .toList()
                ).build();

        return userResponse;
    }

    @Transactional
    public String logout(LogoutRequest request){
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new RefreshTokenNotFoundException("Refresh token not found"));

        refreshToken.setRevoked(true);

        refreshTokenRepository.save(refreshToken);

        return "Logged out successfully";
    }
}
