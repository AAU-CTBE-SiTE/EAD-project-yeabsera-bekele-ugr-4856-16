package com.mendly.repair_service;

import com.mendly.repair_service.security.JwtFilter;
import com.mendly.repair_service.security.OwnershipInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.List;

@Configuration
public class RepairWebConfig implements WebMvcConfigurer {
    private final OwnershipInterceptor ownership;

    public RepairWebConfig(OwnershipInterceptor ownership) {
        this.ownership = ownership;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(ownership).addPathPatterns("/api/**");
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http,
            @Value("${mendly.jwt.secret:MendlyDevelopmentSecretKeyMustBeAtLeast32CharactersLong!}") String secret) throws Exception {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(List.of("http://localhost:5173"));
        c.setAllowedMethods(List.of("*"));
        c.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", c);
        // JwtFilter rejects /api requests without a valid token.
        return http.cors(x -> x.configurationSource(source))
                .csrf(x -> x.disable())
                .addFilterBefore(new JwtFilter(secret), UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(x -> x.anyRequest().permitAll())
                .build();
    }
}
