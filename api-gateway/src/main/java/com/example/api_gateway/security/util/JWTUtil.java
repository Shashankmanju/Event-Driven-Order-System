package com.example.api_gateway.security.util;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

/**
 * JWT Utility class - handles token generation and validation
 *
 * HOW JWT WORKS:
 * 1. User logs in -> JWT is generated with username, role, expiry
 * 2. Token is sent back to client
 * 3. Client includes token in "Authorization: Bearer <token>" header
 * 4. Server validates token on each request
 *
 * TOKEN STRUCTURE: header.payload.signature
 * - Header: Algorithm used (HS256)
 * - Payload: username, role, userId, expiry time
 * - Signature: Encrypted hash to prevent tampering
 *
 * EXPIRY: Token is valid for 24 hours (86400000 ms)
 * After expiry, user must login again
 */
@Component
public class JWTUtil {

    @Value("${jwt.secret}")
    private String SECRET; // Secret key from application.properties

    @Value("${jwt.expiration}")
    private Long expiration; // Token expiry time (24 hours)

    /**
     * Create signing key from secret string
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    /**
     * Generate JWT token with user info
     * @param userId - user's database ID
     * @param username - user's username
     * @param role - user's role (ROLE_USER or ROLE_ADMIN)
     * @return encrypted JWT token string
     */
    public String generateToken(Long userId, String username, String role) {
        // ✅ Use claim() one by one - DO NOT use .claims(map) then .subject()
        // because in JJWT 0.12.x, .claims(map) can overwrite subject/other fields
        return Jwts.builder()
                .subject(username)                                              // who the token is for
                .claim("userId", userId)                                        // custom claim
                .claim("role", role)                                            // custom claim: ROLE_USER or ROLE_ADMIN
                .issuedAt(new Date(System.currentTimeMillis()))                 // issued now
                .expiration(new Date(System.currentTimeMillis() + expiration))  // expires in 24h
                .signWith(getSigningKey())                                       // sign with secret
                .compact();
    }

    /**
     * Validate if token is valid and matches username
     * @return true if valid, false if expired/tampered/invalid
     */
    public boolean validateToken(String token, String username) {
        try {
            String extractedUsername = extractUsername(token);
            return (extractedUsername.equals(username) && !isTokenExpired(token));
        } catch (JwtException e) {
            return false; // Token is invalid/expired/tampered
        }
    }

    /**
     * Check if token has expired
     */
    private boolean isTokenExpired(String token) {
        Date expirationDate = Jwts.parser()
                .verifyWith((javax.crypto.SecretKey) getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration();
        return expirationDate.before(new Date());
    }

    /**
     * Extract username from token
     */
    public String extractUsername(String token) {
        return Jwts.parser()
                .verifyWith((javax.crypto.SecretKey) getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /**
     * Extract role from token (ROLE_USER or ROLE_ADMIN)
     */
    public String extractRole(String token) {
        return (String) Jwts.parser()
                .verifyWith((javax.crypto.SecretKey) getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role");
    }

    /**
     * Extract user ID from token
     */
    public Long extractUserId(String token) {
        return Long.parseLong(
                Jwts.parser()
                        .verifyWith((javax.crypto.SecretKey) getSigningKey())
                        .build()
                        .parseSignedClaims(token)
                        .getPayload()
                        .get("userId").toString()
        );
    }
}

