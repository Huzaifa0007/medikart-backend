package com.medikart.config;

import com.medikart.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                // IMPORTANT
                .cors(cors -> {})

                .authorizeHttpRequests(auth -> auth

                        // Public Auth APIs
                        .requestMatchers(
                                "/api/auth/**"
                        ).permitAll()

                        // Public GET Medicine APIs
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/medicines/**"
                        ).permitAll()

                        // Admin-only Medicine APIs
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/medicines/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/medicines/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/medicines/**"
                        ).hasRole("ADMIN")

                        // Admin Order APIs
                        .requestMatchers(
                                "/api/orders/admin/**"
                        ).hasRole("ADMIN")

                        // Upload APIs
                        .requestMatchers(
                                "/api/upload/**"
                        ).hasRole("ADMIN")

                        // Other APIs require login
                        .anyRequest().authenticated()
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}