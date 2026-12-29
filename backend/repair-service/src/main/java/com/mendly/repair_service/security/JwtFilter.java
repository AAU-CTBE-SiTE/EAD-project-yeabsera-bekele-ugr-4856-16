package com.mendly.repair_service.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.filter.OncePerRequestFilter;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class JwtFilter extends OncePerRequestFilter {
    private final JwtDecoder decoder;

    public JwtFilter(String secret) {
        decoder = NimbusJwtDecoder
                .withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA384"))
                .macAlgorithm(MacAlgorithm.HS384).build();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "OPTIONS".equals(request.getMethod()) || !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Long uid;
        String role;
        try {
            Jwt jwt = decoder.decode(request.getHeader("Authorization").substring("Bearer ".length()));
            uid = ((Number) jwt.getClaim("uid")).longValue();
            role = jwt.getClaimAsString("role");
        } catch (RuntimeException e) {
            response.setStatus(401);
            return;
        }
        request.setAttribute("uid", uid);
        request.setAttribute("role", role);
        String id = String.valueOf(uid);
        // X-User-Id always comes from the token, never from the browser.
        chain.doFilter(new HttpServletRequestWrapper(request) {
            @Override
            public String getHeader(String name) {
                return "X-User-Id".equalsIgnoreCase(name) ? id : super.getHeader(name);
            }

            @Override
            public Enumeration<String> getHeaders(String name) {
                return "X-User-Id".equalsIgnoreCase(name) ? Collections.enumeration(List.of(id)) : super.getHeaders(name);
            }
        }, response);
    }
}
