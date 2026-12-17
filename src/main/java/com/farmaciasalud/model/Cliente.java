package com.farmaciasalud.model;

import lombok.Getter;
import lombok.Setter;
import lombok.AccessLevel;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import jakarta.persistence.*;

@Getter
@Setter
@Entity @Table(name = "clientes")
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String nombre;
    @Column(unique = true, nullable = false, length = 8)
    private String dni;
    @Column(length = 20)
    private String telefono;
    @Column(length = 120)
    private String email;
    @Column(length = 200)
    private String direccion;
    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;
    @Column(nullable = false)
    private Boolean activo = true;
    @CreationTimestamp @Column(name = "created_at", updatable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;
    @UpdateTimestamp @Column(name = "updated_at")
    @Setter(AccessLevel.NONE)
    private LocalDateTime updatedAt;

    public Cliente() {}
}
