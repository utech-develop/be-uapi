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
        return "OPTIONS".equals(request.getMethod()) || path.equals("/api/v1/auth/customer/otp")
                || ("GET".equals(request.getMethod()) && path.matches("/api/v1/companies/[0-9]+/tour-images/[0-9]+"))
                || ("POST".equals(request.getMethod()) && path.matches("/api/v1/tours/[0-9]+/quote-requests"))
                || path.startsWith("/api/v1/signups")
                || path.equals("/api/v1/auth/customer/verify") || path.equals("/api/v1/auth/admin/otp")
                || path.equals("/api/v1/auth/admin/verify") || path.equals("/api/v1/auth/admin/session/refresh")
                || ("POST".equals(request.getMethod())
                    && (path.equals("/api/v1/auth/customer/social") || path.equals("/api/v1/auth/admin/social")))
                || path.equals("/api/v1/auth/admin/session/logout")
                || path.equals("/api/v1/auth/customer/session/refresh")
                || path.equals("/api/v1/auth/customer/session/logout")
                // SignalR: trình duyệt không gắn được header khi mở WebSocket; hub tự xác thực (header hoặc ?access_token=)
                || path.startsWith("/hubs/")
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
            var identity = tokens.identity(authorization.substring(7));
            var user = auth.findById(identity.userId()).orElseThrow(() -> new IllegalArgumentException("Unknown user"));
            if (!"ACTIVE".equals(user.status()) || !identity.accountType().equals(user.accountType())) throw new IllegalArgumentException("Inactive or changed account");
            boolean adminRoute = request.getRequestURI().startsWith("/api/v1/auth/admin/");
            boolean systemAdminRoute = request.getRequestURI().startsWith("/api/v1/system/admin/");
            boolean customerRoute = request.getRequestURI().startsWith("/api/v1/auth/customer/");
            if ((adminRoute && !isAdminPortalAccount(user.accountType()))
                    || (systemAdminRoute && !"SUPER_ADMIN".equals(user.accountType()))
                    || (customerRoute && !"CUSTOMER".equals(user.accountType()))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "This account type cannot access this authentication route");
                return;
            }
            request.setAttribute("authenticatedUserId", identity.userId());
            chain.doFilter(request, response);
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Access token is invalid or expired");
        }
    }

    private boolean isAdminPortalAccount(String accountType) {
        return "SUPER_ADMIN".equals(accountType) || "BUSINESS_OWNER".equals(accountType) || "INDIVIDUAL".equals(accountType);
    }
}
