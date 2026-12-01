package com.farmaciasalud.config;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.farmaciasalud.model.Usuario;
import com.farmaciasalud.repository.UsuarioRepository;

/**
 * Crea usuarios iniciales si la tabla está vacía.
 * Se ejecuta automáticamente al arrancar la aplicación.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository repo;
    private final PasswordEncoder passEncoder;
    private final String adminPassword;
    private final String employeePassword;

    public DataSeeder(
            UsuarioRepository repo,
            PasswordEncoder passEncoder,
            @Value("${app.seed.admin-password:}") String adminPassword,
            @Value("${app.seed.employee-password:}") String employeePassword) {
        this.repo = repo;
        this.passEncoder = passEncoder;
        this.adminPassword = adminPassword;
        this.employeePassword = employeePassword;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;

        String resolvedAdminPwd = resolvePassword(adminPassword);
        String resolvedEmpPwd = resolvePassword(employeePassword);

        Usuario admin = new Usuario();
        admin.setUsername("admin");
        admin.setPassword(passEncoder.encode(resolvedAdminPwd));
        admin.setNombreCompleto("Administrador del Sistema");
        admin.setRol(Usuario.Rol.ADMIN);
        repo.save(admin);

        Usuario emp1 = new Usuario();
        emp1.setUsername("empleado1");
        emp1.setPassword(passEncoder.encode(resolvedEmpPwd));
        emp1.setNombreCompleto("María García López");
        emp1.setRol(Usuario.Rol.EMPLEADO);
        repo.save(emp1);

        Usuario emp2 = new Usuario();
        emp2.setUsername("empleado2");
        emp2.setPassword(passEncoder.encode(resolvedEmpPwd));
        emp2.setNombreCompleto("Carlos Quispe Mamani");
        emp2.setRol(Usuario.Rol.EMPLEADO);
        repo.save(emp2);
    }

    private String resolvePassword(String configured) {
        return (configured != null && !configured.isBlank())
                ? configured
                : UUID.randomUUID().toString();
    }
}
