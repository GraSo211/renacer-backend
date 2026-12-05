package com.renacer.renacer.configuration.security;

import java.io.IOException;
import java.util.Collection;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtTokenValidator extends OncePerRequestFilter {

    private static final String BEARER = "Bearer ";

    private JwtUtils jwtUtils;

    public JwtTokenValidator(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null) {
            Authentication authentication;
            try {
                authentication = authenticate(header);
            } catch (JWTVerificationException | IllegalArgumentException e) {
                // Token vencido, mal firmado o mal formado: 401 en vez de un error 500.
                SecurityContextHolder.clearContext();
                writeUnauthorized(request, response);
                return;
            }
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
        }
        filterChain.doFilter(request, response);

    }

    private Authentication authenticate(String header) {
        if (!header.startsWith(BEARER) || header.length() == BEARER.length()) {
            throw new IllegalArgumentException("Authorization header mal formado");
        }
        DecodedJWT decodedJWT = jwtUtils.validateToken(header.substring(BEARER.length()));
        String username = jwtUtils.extractUsername(decodedJWT);
        String stringAuthorities = jwtUtils.getSpecificClaim(decodedJWT, "authorities").asString();
        if (username == null || stringAuthorities == null) {
            throw new IllegalArgumentException("Token sin usuario o sin permisos");
        }
        Collection<? extends GrantedAuthority> authorities = AuthorityUtils
                .commaSeparatedStringToAuthorityList(stringAuthorities);
        return new UsernamePasswordAuthenticationToken(username, null, authorities);
    }

    private void writeUnauthorized(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"timestamp\":" + System.currentTimeMillis()
                + ",\"status\":401,\"error\":\"Token inválido o vencido.\",\"message\":\"Inicie sesión nuevamente.\""
                + ",\"path\":\"" + request.getRequestURI().replace("\\", "\\\\").replace("\"", "\\\"") + "\"}");
    }

}
