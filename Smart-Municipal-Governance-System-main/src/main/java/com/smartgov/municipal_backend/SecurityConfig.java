package com.smartgov.municipal_backend; // or your config package

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // CRITICAL FIX: Disable CSRF for external, non-browser clients like Swing
        http.csrf(csrf -> csrf.disable()) 
            .authorizeHttpRequests(auth -> auth
                // Allow access to all endpoints for testing purposes
                .anyRequest().permitAll() 
            );
        return http.build();
    }
}