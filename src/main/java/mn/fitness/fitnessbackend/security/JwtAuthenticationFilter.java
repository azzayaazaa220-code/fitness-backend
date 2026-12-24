
package mn.fitness.fitnessbackend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mn.fitness.fitnessbackend.auth.AppUser;
import mn.fitness.fitnessbackend.auth.AppUserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final AppUserRepository appUserRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            AppUserRepository appUserRepository) {

        this.jwtService = jwtService;
        this.appUserRepository = appUserRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        if (authorization == null ||
                !authorization.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = authorization.substring(7);

            Claims claims = jwtService.extractClaims(token);

            String email = claims.getSubject();
            String userId = claims.get("userId", String.class);

            if (email == null || userId == null) {
                LOGGER.warn("JWT rejected for {} {}: required identity claims are missing",
                        request.getMethod(), request.getRequestURI());
            } else if (SecurityContextHolder.getContext()
                    .getAuthentication() == null) {
                appUserRepository.findByEmail(email)
                        .filter(user -> userId.equals(user.getId()))
                        .ifPresentOrElse(
                                user -> authenticate(request, user),
                                () -> LOGGER.warn(
                                        "JWT rejected for {} {}: subject/user id does not match a MongoDB user",
                                        request.getMethod(), request.getRequestURI())
                        );
            }

        } catch (JwtException | IllegalArgumentException exception) {
            LOGGER.warn("JWT validation failed for {} {}: {}",
                    request.getMethod(), request.getRequestURI(),
                    exception.getMessage());
            SecurityContextHolder.clearContext();
        } catch (DataAccessException exception) {
            LOGGER.error("Could not load JWT user from MongoDB for {} {}",
                    request.getMethod(), request.getRequestURI(), exception);
            throw exception;
        }

        filterChain.doFilter(request, response);
    }

    private void authenticate(
            HttpServletRequest request,
            AppUser user) {

        String role = user.getRole() == null || user.getRole().isBlank()
                ? "USER"
                : user.getRole().trim().toUpperCase(Locale.ROOT);
        if (role.startsWith("ROLE_")) {
            role = role.substring("ROLE_".length());
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );

        authentication.setDetails(
                new WebAuthenticationDetailsSource()
                        .buildDetails(request)
        );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }
}
