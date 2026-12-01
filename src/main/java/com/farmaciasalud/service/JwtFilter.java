package com.farmaciasalud.service;

import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        // Si aún no hay autenticación en el SecurityContext, intentamos validar token local interno
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            String header = request.getHeader("Authorization");
            if (header != null && header.startsWith("Bearer ")) {
                String token = header.substring(7);
                try {
                    if (jwtService.isTokenValid(token)) {
                        String username = jwtService.extraerUsername(token);
                        String rol = jwtService.extraerRol(token);
                        List<SimpleGrantedAuthority> authorities = rol != null
                                ? List.of(new SimpleGrantedAuthority("ROLE_" + rol))
                                : List.of();
                        var auth = new UsernamePasswordAuthenticationToken(username, null, authorities);
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                } catch (Exception ex) {
                    // Si el token es de Keycloak (firmado por RSA) o ajeno a JwtService local,
                    // no rompemos el flujo ni limpiamos el contexto: permitimos que el BearerTokenAuthenticationFilter
                    // de Spring OAuth2 Resource Server lo procese con los certificados de Keycloak.
                }
            }
        }
        chain.doFilter(request, response);
    }
}
