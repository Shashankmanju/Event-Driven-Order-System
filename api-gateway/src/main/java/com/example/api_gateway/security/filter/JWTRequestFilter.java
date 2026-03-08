package com.example.api_gateway.security.filter;

import com.example.api_gateway.security.util.JWTUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

/**
 * JWT Filter - runs on EVERY request to check authentication
 *
 * FLOW:
 * 1. Extract "Authorization" header from request
 * 2. Get token from "Bearer <token>"
 * 3. Validate token using JWTUtil
 * 4. Extract username and role from token
 * 5. Set authentication in Spring Security context
 * 6. Continue to next filter/controller
 *
 * If token is missing/invalid -> request is REJECTED (401 Unauthorized)
 * If token is valid -> request is ALLOWED to proceed
 */
@Component
public class JWTRequestFilter extends OncePerRequestFilter {

    private final JWTUtil jwtUtil;

    public JWTRequestFilter(JWTUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        // Step 1: Get Authorization header
        final String authHeader = request.getHeader("Authorization");
        String jwt = null;
        String username = null;

        // Step 2: Check if header exists and starts with "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7); // Remove "Bearer " prefix

            if (!jwt.isBlank()) {
                try {
                    // Step 3: Extract username from token
                    username = jwtUtil.extractUsername(jwt);

                    // Step 4: Validate token
                    if (jwtUtil.validateToken(jwt, username)) {
                        // Step 5: Extract role and create authentication
                        String role = jwtUtil.extractRole(jwt);

                        // ✅ Null check - if role is missing in token, reject
                        if (role == null || role.isBlank()) {
                            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Role missing in token");
                            return;
                        }

                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(
                                        username,
                                        null,
                                        List.of(new SimpleGrantedAuthority(role))
                                );

                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        // Step 6: Set authentication in context (user is now authenticated!)
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                } catch (Exception e) {
                    // Token is invalid/expired/tampered
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT Token");
                    return; // Stop processing
                }
            }
        }

        // Continue to next filter or controller
        chain.doFilter(request, response);
    }
}

