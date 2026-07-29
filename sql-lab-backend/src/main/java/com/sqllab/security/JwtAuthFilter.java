package com.sqllab.security;

import com.sqllab.entity.UserRole;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthFilter implements Filter {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = httpRequest.getRequestURI();

        // Allow CORS preflight and public endpoints
        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())
                || path.startsWith("/api/v1/auth/login")
                || path.startsWith("/h2-console")) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (jwtUtil.validateToken(token)) {
                Claims claims = jwtUtil.extractClaims(token);
                Long userId = Long.parseLong(claims.getSubject());
                String email = claims.get("email", String.class);
                UserRole role = UserRole.valueOf(claims.get("role", String.class));

                AuthContext.setCurrentUser(userId, email, role);
                httpRequest.setAttribute("userId", userId);
                httpRequest.setAttribute("userRole", role.name());

                try {
                    chain.doFilter(request, response);
                } finally {
                    AuthContext.clear();
                }
                return;
            }
        }

        // If authorization header missing or invalid for protected routes
        if (path.startsWith("/api/")) {
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"error\": \"Unauthorized - Valid JWT Bearer token required\"}");
            return;
        }

        chain.doFilter(request, response);
    }
}
