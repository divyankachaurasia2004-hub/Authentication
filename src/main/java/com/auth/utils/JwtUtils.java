package com.auth.utils;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.auth.model.TokenType;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {

    @Value("${secret.key}")
    private String SECRET_KEY;

    @Value("${token.issuer.name}")
    private String ISSUER_NAME;

    // =============================================================
    // 🔐 Helper: Convert secret string to a SecretKey
    // =============================================================
    private SecretKey getSecretKey() {
        byte[] secretKeyBytes = SECRET_KEY.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(secretKeyBytes);
    }

    // =============================================================
    // 🔑 Generate Authentication Token (Access Token)
    // =============================================================
    public String generateAuthToken(String subject, String tokenType) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(Constants.TYPE_KEY, tokenType);
        return generateToken(claims, subject, tokenType);
    }

    // =============================================================
    // 🧩 Generate a JWT Token (used by both access/refresh)
    // =============================================================
    public String generateToken(Map<String, Object> claims, String subject, String type) {
        long expirationMillis = type.equals(TokenType.AUTH_TOKEN)
                ? 1000 * 60 * 60 * 24 // 24 hours for AUTH_TOKEN
                : 1000 * 60 * 60 * 48; // 48 hours for REFRESH_TOKEN

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuer(ISSUER_NAME)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expirationMillis))
                .claim("type", type)
                .signWith(getSecretKey())
                .compact();
    }

    // =============================================================
    // 🔄 Generate Refresh Token
    // =============================================================
    public String generateRefreshToken(Map<String, Object> claims, String subject, String type) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuer(ISSUER_NAME)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24 * 7)) // 7 days
                .claim("type", type)
                .signWith(getSecretKey())
                .compact();
    }

    // =============================================================
    // 🧾 Extract username (email) from token
    // =============================================================
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // =============================================================
    // 📄 Extract all claims
    // =============================================================
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // =============================================================
    // ⏰ Check if token expired
    // =============================================================
    public boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    // =============================================================
    // 🧠 Extract token type (AUTH_TOKEN / REFRESH_TOKEN)
    // =============================================================
    public String extractTokenType(String token) {
        return extractAllClaims(token).get("type", String.class);
    }

    // =============================================================
    // ✅ Validate token with email
    // =============================================================
    public boolean validateToken(String token, String email) {
        String username = extractUsername(token);
        return (username.equals(email) && !isTokenExpired(token));
    }

    // =============================================================
    // ✅ Validate token with UserDetails
    // =============================================================
    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
