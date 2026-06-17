package com.example.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.demo.exception.AuthenticationException;
import com.example.demo.service.TokenService;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;

    @Autowired
    public AuthInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        
        // Allow public paths: login, signup, uploads, and error forwarding
        if (path.startsWith("/api/auth/login") || 
            path.startsWith("/api/auth/signup") || 
            path.startsWith("/uploads/") ||
            path.startsWith("/error")) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new AuthenticationException("Missing or invalid authorization token");
        }

        String token = authHeader.substring(7);
        if (!tokenService.isValidToken(token)) {
            throw new AuthenticationException("Session expired or invalid token");
        }

        request.setAttribute("currentUser", tokenService.getUserFromToken(token));
        return true;
    }
}
