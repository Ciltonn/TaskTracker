package org.project.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    @Autowired
    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        log.debug("Request {} {}, Authorization header = [{}]", request.getMethod(), request.getRequestURI(), authHeader);
        if(authHeader==null || !authHeader.startsWith("Bearer ")) {
            log.debug("No valid Bearer token, skipping auth");
            filterChain.doFilter(request, response);
            return;
        }
        String jwt = authHeader.substring(7);
        boolean valid = jwtService.isTokenValid(jwt);
        log.debug("JWT valid = {}", valid);
        if(valid) {
            String email = jwtService.extractUsername(jwt);
            Long userId = jwtService.extractUserId(jwt);
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(email, userId, List.of(new SimpleGrantedAuthority("ROLE_USER")));
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            log.debug("Authentication set for user = {}, userId = {}", email, userId);
        }
        filterChain.doFilter(request, response);
    }
}
