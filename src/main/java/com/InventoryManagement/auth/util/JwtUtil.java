package com.InventoryManagement.auth.util;

import com.InventoryManagement.auth.entity.Role;
import com.InventoryManagement.auth.entity.User;
import com.InventoryManagement.auth.entity.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    @Value("${application.security.accesstoken.expiration}")
    private long accessTokenExpiration;

    @Value("${application.security.refreshtoken.expiration}")
    private long refreshTokenExpiration;

    public String generateAccessToken(User user){
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("userId", user.getId())
                .claim("roles",
                        user.getUserRoles()
                                .stream()
                                .map(UserRole::getRole)
                                .map(Role::getName)
                                .toList())
                .issuedAt(new Date())
                .expiration(
                        new Date(
                                System.currentTimeMillis() + accessTokenExpiration
                        )
                )
                .signWith(getSigningKey())
                .compact();
    }

    public String generateRefreshToken(User user){
        return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(new Date())
                .expiration(
                        new Date(
                                System.currentTimeMillis() + refreshTokenExpiration
                        )
                )
                .signWith(getSigningKey())
                .compact();
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(
                secretKey.getBytes(StandardCharsets.UTF_8)
        );
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public Date extractExpiration(String token) {
        return extractClaims(token).getExpiration();
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token)
                .before(new Date());
    }

    public Claims extractClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token) {

        try {
            return !isTokenExpired(token);
        } catch (Exception ex) {
            return false;
        }
    }

    public Long extractUserId(String token) {

        Claims claims = extractClaims(token);

        return claims.get(
                "userId",
                Long.class
        );
    }

}
