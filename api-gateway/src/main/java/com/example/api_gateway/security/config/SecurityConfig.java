package com.example.api_gateway.security.config;

import com.example.api_gateway.security.filter.JWTRequestFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security Configuration - Controls API access
 *
 * SECURITY RULES:
 * 1. /auth/signup        - PUBLIC  (anyone can register)
 * 2. /auth/login         - PUBLIC  (anyone can login)
 * 3. GET  /api/products  - PUBLIC  (anyone can view products, no token needed)
 * 4. POST /api/products  - ADMIN ONLY (only adminddd can add products)
 * 5. POST /create        - USER or ADMIN (any logged-in user can create orders)
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JWTRequestFilter jwtRequestFilter;

    public SecurityConfig(JWTRequestFilter jwtRequestFilter) {
        this.jwtRequestFilter = jwtRequestFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth

                // ✅ RULE 1 & 2: /auth/signup and /auth/login are PUBLIC
                .requestMatchers("/auth/**").permitAll()

                // ✅ RULE 3: GET /api/products is PUBLIC (no token needed)
                // Must specify HttpMethod.GET so POST is NOT included here
                .requestMatchers(HttpMethod.GET, "/api/products").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()

                // ✅ RULE 4: POST /api/products is ADMIN ONLY
                // Must specify HttpMethod.POST so GET is NOT affected
                .requestMatchers(HttpMethod.POST, "/api/products").hasAuthority("ROLE_ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/products/**").hasAuthority("ROLE_ADMIN")

                // ✅ RULE 5: POST /create is for any authenticated user (USER or ADMIN)
                .requestMatchers(HttpMethod.POST, "/create").authenticated()

                // All other requests must be authenticated
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}



