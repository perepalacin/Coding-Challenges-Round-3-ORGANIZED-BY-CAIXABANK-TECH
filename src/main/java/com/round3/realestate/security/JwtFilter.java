package com.round3.realestate.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.round3.realestate.payload.responses.GenericResponse;
import com.round3.realestate.service.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.SignatureException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private static final List<Pattern> PUBLIC_ROUTES = List.of(
            Pattern.compile("^/api/health"),
            Pattern.compile("^/api/auth/[^/]+$"),
            Pattern.compile("^/api/scrape"),
            Pattern.compile("^/api/auction/create"),
            Pattern.compile("^/api/auction/[^/]+$"),
            Pattern.compile("^/api/auction/[^/]+/close$")
    );

    private boolean isPublicRoute(String requestPath) {
        return PUBLIC_ROUTES.stream().anyMatch(pattern -> pattern.matcher(requestPath).matches());
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (isPublicRoute(request.getServletPath())) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        String token = null;
        Long userId = null;

        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
                userId = (Long.parseLong(jwtService.extractUserId(token)));
            }

            if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                if (jwtService.validateToken(token, userId)) {
                    List<GrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority("USER"));
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userId,
                            null,
                            authorities
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                throw new Exception("Unauthorized request");
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            ObjectMapper objectMapper = new ObjectMapper();
            response.getWriter().write(objectMapper.writeValueAsString(new GenericResponse(false, null, "Unauthorised: Full authentication is required to access this resource")));  // Serialize and write object to response
            return;
        }

        filterChain.doFilter(request, response);
    }
}
