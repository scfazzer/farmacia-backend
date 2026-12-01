package com.farmaciasalud.config;

import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

@Component
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Set<GrantedAuthority> authorities = new HashSet<>(new JwtGrantedAuthoritiesConverter().convert(jwt));
        addRoles(jwt.getClaim("realm_access"), authorities);
        if (jwt.getClaim("resource_access") instanceof Map<?, ?> clients) {
            clients.values().forEach(client -> addRoles(client, authorities));
        }
        String username = jwt.getClaimAsString("preferred_username");
        return new JwtAuthenticationToken(jwt, authorities,
                username == null || username.isBlank() ? jwt.getSubject() : username);
    }

    private void addRoles(Object access, Set<GrantedAuthority> authorities) {
        if (access instanceof Map<?, ?> claims && claims.get("roles") instanceof Collection<?> roles) {
            roles.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .map(String::trim)
                    .filter(role -> !role.isEmpty())
                    .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                    .map(role -> new SimpleGrantedAuthority(role.toUpperCase(Locale.ROOT)))
                    .forEach(authorities::add);
        }
    }
}
