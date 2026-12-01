package com.farmaciasalud.security;

import com.farmaciasalud.config.KeycloakJwtAuthenticationConverter;
import com.farmaciasalud.model.Usuario;
import com.farmaciasalud.service.JwtFilter;
import com.farmaciasalud.service.JwtService;
import com.farmaciasalud.service.SecurityContextService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SecurityAndJwtTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void jwtServiceGeneratesAndValidatesTokens() {
        JwtService jwtService = new JwtService("FarmaciaTestSecretKeyQueTieneMasDe32Bytes2026!");
        Usuario u = new Usuario();
        u.setId(1L);
        u.setUsername("admin");
        u.setNombreCompleto("Admin Sistema");
        u.setRol(Usuario.Rol.ADMIN);

        var authResp = jwtService.buildAuthResponse(u);
        String token = authResp.getToken();

        assertThat(jwtService.isTokenValid(token)).isTrue();
        assertThat(jwtService.extraerUsername(token)).isEqualTo("admin");
        assertThat(jwtService.extraerRol(token)).isEqualTo("ADMIN");

        assertThat(jwtService.isTokenValid("invalid.token.here")).isFalse();
        assertThat(jwtService.extraerRol("invalid.token.here")).isNull();

        JwtService autoKeyService = new JwtService("");
        String autoToken = autoKeyService.generarToken(u);
        assertThat(autoKeyService.isTokenValid(autoToken)).isTrue();
    }

    @Test
    void keycloakConverterExtractsRealmClientRolesAndScopes() {
        KeycloakJwtAuthenticationConverter converter = new KeycloakJwtAuthenticationConverter();
        Jwt jwt = new Jwt(
                "token-val",
                Instant.now(),
                Instant.now().plusSeconds(300),
                Map.of("alg", "RS256"),
                Map.of(
                        "sub", "sub-123",
                        "preferred_username", "kc_admin",
                        "realm_access", Map.of("roles", List.of("admin", "ROLE_USER")),
                        "resource_access", Map.of("farmacia-frontend", Map.of("roles", List.of("empleado"))),
                        "scope", List.of("openid", "profile")
                )
        );

        AbstractAuthenticationToken auth = converter.convert(jwt);
        assertThat(auth.getName()).isEqualTo("kc_admin");
        assertThat(auth.getAuthorities())
                .extracting("authority")
                .contains("ROLE_ADMIN", "ROLE_USER", "ROLE_EMPLEADO", "SCOPE_openid", "SCOPE_profile");

        Jwt fallbackJwt = new Jwt(
                "t2",
                Instant.now(),
                Instant.now().plusSeconds(60),
                Map.of("alg", "RS256"),
                Map.of("sub", "sub-only")
        );
        assertThat(converter.convert(fallbackJwt).getName()).isEqualTo("sub-only");
    }

    @Test
    void securityContextServiceHandlesAnonymousInternalAndJwt() {
        SecurityContextService svc = new SecurityContextService();

        assertThat(svc.getCurrentUsername()).isEqualTo("anónimo");
        assertThat(svc.getCurrentRoles()).isEmpty();
        assertThat(svc.getCurrentUserSummary()).containsEntry("authenticated", false);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("emp1", null, List.of(new SimpleGrantedAuthority("ROLE_EMPLEADO")))
        );
        assertThat(svc.getCurrentUsername()).isEqualTo("emp1");
        assertThat(svc.getCurrentRoles()).containsExactly("ROLE_EMPLEADO");
        assertThat(svc.getCurrentUserSummary()).containsEntry("tokenType", "Internal Session / Legacy Bearer");

        Jwt jwt = new Jwt(
                "tok",
                Instant.now(),
                Instant.now().plusSeconds(60),
                Map.of("alg", "RS256"),
                Map.of("sub", "s1", "preferred_username", "kc_user", "email", "u@test.com", "name", "KC User")
        );
        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")), "kc_user")
        );
        Map<String, Object> summary = svc.getCurrentUserSummary();
        assertThat(summary)
                .containsEntry("tokenType", "Keycloak / OAuth2 Resource Server JWT")
                .containsEntry("username", "kc_user")
                .containsEntry("email", "u@test.com");
    }

    @Test
    void jwtFilterAuthenticatesValidInternalBearerToken() throws Exception {
        JwtService jwtService = new JwtService("FarmaciaTestSecretKeyQueTieneMasDe32Bytes2026!");
        JwtFilter filter = new JwtFilter(jwtService);
        Usuario u = new Usuario();
        u.setId(1L);
        u.setUsername("admin");
        u.setNombreCompleto("Admin");
        u.setRol(Usuario.Rol.ADMIN);
        String token = jwtService.generarToken(u);

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse res = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(req, res, chain);

        verify(chain).doFilter(req, res);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo("admin");
    }
}
