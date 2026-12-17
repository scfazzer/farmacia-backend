package com.farmaciasalud.model;

import lombok.Getter;
import lombok.Setter;
import lombok.AccessLevel;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import jakarta.persistence.*;

@Getter
@Setter
@Entity @Table(name = "proveedores")
public class Proveedor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String nombre;
    @Column(unique = true, nullable = false, length = 11)
    private String ruc;
    @Column(length = 200)
    private String direccion;
    @Column(length = 20)
    private String telefono;
    @Column(length = 120)
    private String email;
    @Column(nullable = false)
    private Boolean activo = true;
    @CreationTimestamp @Column(name = "created_at", updatable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;
    @UpdateTimestamp @Column(name = "updated_at")
    @Setter(AccessLevel.NONE)
    private LocalDateTime updatedAt;

    public Proveedor() {}
}
