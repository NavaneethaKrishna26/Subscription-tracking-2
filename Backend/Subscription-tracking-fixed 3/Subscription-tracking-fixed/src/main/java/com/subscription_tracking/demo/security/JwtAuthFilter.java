package com.subscription_tracking.demo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtAuthFilter(JwtUtil jwtService,
                         UserDetailsService userDetailsService) {
        this.jwtUtil = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        // 🟡 STEP 1: Get Authorization header
        String authHeader = request.getHeader("Authorization");

        // 🟡 STEP 2: If no token → skip filter
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        // 🟡 STEP 3: Extract token from header
        String token = authHeader.substring(7);

        String username;

        try {
            // 🟡 STEP 4: Extract username from token
            username = jwtUtil.extractUsername(token);
        } catch (Exception e) {
            // ❌ Invalid/malformed token → reject with 401, do NOT continue chain
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Invalid or malformed JWT token\"}");
            return;
        }

        // 🟡 STEP 5: If already authenticated → skip
        if (username == null || isUserAlreadyAuthenticated()) {
            chain.doFilter(request, response);
            return;
        }

        // 🟡 STEP 6: Load user from DB
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(username);

        // 🟡 STEP 7: Validate token (username + expiry)
        // BUG FIX: previously called chain.doFilter() on invalid token,
        // allowing the request to continue unauthenticated.
        if (!jwtUtil.validateToken(token, userDetails.getUsername())) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Token validation failed or token expired\"}");
            return;
        }

        // 🟡 STEP 8: Create authentication object
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        // 🟡 STEP 9: Attach request details (IP, session)
        authentication.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request)
        );

        // 🟡 STEP 10: Set authentication in SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 🟡 STEP 11: Continue filter chain
        chain.doFilter(request, response);
    }

    // ✅ Helper method → improves readability
    private boolean isUserAlreadyAuthenticated() {
        return SecurityContextHolder
                .getContext()
                .getAuthentication() != null;
    }
}
