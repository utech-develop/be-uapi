package com.unou.bootstrap.security;

import com.unou.application.port.out.AccessTokenPort;
import com.unou.application.port.out.AuthPort;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AccessTokenFilter extends OncePerRequestFilter {
    private final AccessTokenPort tokens;
    private final AuthPort auth;

    public AccessTokenFilter(AccessTokenPort tokens, AuthPort auth) {
        this.tokens = tokens;
        this.auth = auth;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "OPTIONS".equals(request.getMethod()) || path.equals("/api/v1/auth/register") || path.equals("/api/v1/auth/login")
                || path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs") || path.startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Bearer access token is required");
            return;
        }
        try {
            long userId = tokens.subject(authorization.substring(7));
            var user = auth.findById(userId).orElseThrow(() -> new IllegalArgumentException("Unknown user"));
            if (!"ACTIVE".equals(user.status())) throw new IllegalArgumentException("Inactive user");
            request.setAttribute("authenticatedUserId", userId);
            chain.doFilter(request, response);
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Access token is invalid or expired");
        }
    }
}
