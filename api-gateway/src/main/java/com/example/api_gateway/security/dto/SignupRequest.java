package com.example.api_gateway.security.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for user signup
 *
 * Role is NOT required in request - it's auto-assigned:
 * - username "adminddd" → ADMIN role
 * - All others → USER role
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {
    private String username;
    private String email;
    private String password;
    // Role field removed - auto-assigned by server
}

