package com.farmaciasalud.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class SecurityContextService {

    public Map<String, Object> getCurrentUserSummary() {
        Authentication auth = currentAuthentication();
        if (auth == null) {
            return Map.of("authenticated", false, "message", "No hay usuario autenticado en el contexto actual.");
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("authenticated", true);
        summary.put("principalName", auth.getName());
        summary.put("authorities", roles(auth));
        summary.put("username", auth.getName());
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            var jwt = jwtAuth.getToken();
            summary.put("tokenType", "Keycloak / OAuth2 Resource Server JWT");
            String username = jwt.getClaimAsString("preferred_username");
            if (username != null) {
                summary.put("username", username);
            }
            summary.put("email", jwt.getClaimAsString("email"));
            summary.put("fullName", jwt.getClaimAsString("name"));
            summary.put("issuer", jwt.getIssuer() == null ? null : jwt.getIssuer().toString());
            summary.put("subject", jwt.getSubject());
            summary.put("issuedAt", jwt.getIssuedAt());
            summary.put("expiresAt", jwt.getExpiresAt());
            summary.put("claims", jwt.getClaims());
        } else {
            summary.put("tokenType", "Internal Session / Legacy Bearer");
        }
        return summary;
    }

    public String getCurrentUsername() {
        Authentication auth = currentAuthentication();
        return auth == null ? "anónimo" : auth.getName();
    }

    public List<String> getCurrentRoles() {
        Authentication auth = currentAuthentication();
        return auth == null ? List.of() : roles(auth);
    }

    private Authentication currentAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() ? auth : null;
    }

    private List<String> roles(Authentication auth) {
        return auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
    }
}
