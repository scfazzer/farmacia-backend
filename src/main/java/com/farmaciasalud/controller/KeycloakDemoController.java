package com.farmaciasalud.controller;

import com.farmaciasalud.service.SecurityContextService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controlador de prueba y validación de seguridad con Keycloak y Spring Security.
 */
@RestController
@RequestMapping("/api/demo")
public class KeycloakDemoController {

    private final SecurityContextService securityContextService;

    public KeycloakDemoController(SecurityContextService securityContextService) {
        this.securityContextService = securityContextService;
    }

    @GetMapping("/public")
    public ResponseEntity<Map<String, Object>> getPublic() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "SUCCESS");
        response.put("access", "PUBLIC");
        response.put("message", "La API de Farmacia Salud está lista para recibir solicitudes.");
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/empleado")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getEmpleado() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "SUCCESS");
        response.put("access", "ROLE_EMPLEADO / ROLE_ADMIN");
        response.put("message", "Acceso concedido a recurso protegido para EMPLEADO o ADMIN.");
        response.put("username", securityContextService.getCurrentUsername());
        response.put("roles", securityContextService.getCurrentRoles());
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAdmin() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "SUCCESS");
        response.put("access", "ROLE_ADMIN");
        response.put("message", "Acceso concedido exclusivamente a usuarios con rol ADMIN.");
        response.put("username", securityContextService.getCurrentUsername());
        response.put("roles", securityContextService.getCurrentRoles());
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getMe() {
        Map<String, Object> summary = securityContextService.getCurrentUserSummary();
        return ResponseEntity.ok(summary);
    }
}
