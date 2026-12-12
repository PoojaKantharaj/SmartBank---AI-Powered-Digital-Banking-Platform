package com.smartbank.auth.config;

import com.smartbank.auth.entity.User;
import com.smartbank.auth.enums.Role;
import com.smartbank.auth.repository.UserRepository;
import com.smartbank.auth.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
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
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null
                && authHeader.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            String token = authHeader.substring(7);

            try {
                if (jwtService.isTokenValid(token)) {

                    Long userId = jwtService.extractUserId(token);

                    Role role = Role.valueOf(
                            jwtService.extractRole(token)
                    );
                    User user = userRepository.findById(userId)
                            .orElse(null);
                    if (user != null && user.isActive()) {

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        userId,
                                        null,
                                        List.of(
                                                new SimpleGrantedAuthority(
                                                        "ROLE_" + role.name()
                                                )
                                        )
                                );


                        authentication.setDetails(
                                new WebAuthenticationDetailsSource()
                                        .buildDetails(request)
                        );

                        SecurityContextHolder.getContext()
                                .setAuthentication(authentication);log.info("User authenticated successfully. User ID: {}", userId);

                    } else if (user == null) {

                        log.warn("Authentication rejected: user not found. User ID: {}", userId);

                    } else {

                        log.warn("Authentication rejected: account is inactive. User ID: {}", userId);
                    }

                } else {
                    log.warn("Authentication rejected: JWT is invalid or expired");
                }

            } catch (JwtException | IllegalArgumentException exception) {
                log.warn("JWT authentication failed: {}",
                        exception.getClass().getSimpleName());
                SecurityContextHolder.clearContext();
            }
        }
        else if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("No Bearer token found for request: {}", request.getRequestURI());
        }

        filterChain.doFilter(request, response);
    }

}
