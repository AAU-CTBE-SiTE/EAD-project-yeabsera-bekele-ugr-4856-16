package com.mendly.repair_service;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;
import java.util.List;

// DEVELOPMENT ONLY: every request is allowed. Add JWT checks before deploying.
@Configuration
public class RepairWebConfig {
    @Bean
    SecurityFilterChain chain(HttpSecurity http) throws Exception {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(List.of("http://localhost:5173"));
        c.setAllowedMethods(List.of("*"));
        c.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", c);
        return http.cors(x -> x.configurationSource(source))
                .csrf(x -> x.disable())
                .authorizeHttpRequests(x -> x.anyRequest().permitAll())
                .build();
    }
}
