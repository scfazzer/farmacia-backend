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
@Entity @Table(name = "medicamentos")
public class Medicamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 200)
    private String nombre;
    @Column(name = "principio_activo", nullable = false, length = 150)
    private String principioActivo;
    @Column(length = 100)
    private String presentacion;
    @Column(length = 50)
    private String concentracion;
    @Column(name = "precio_venta", nullable = false)
    private Double precioVenta;
    @Column(name = "precio_compra")
    private Double precioCompra;
    @Column(nullable = false)
    private Integer stock = 0;
    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo = 5;
    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;
    @Column(name = "requiere_receta", nullable = false)
    private Boolean requiereReceta = false;
    @Column(nullable = false)
    private Boolean activo = true;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;
    @CreationTimestamp @Column(name = "created_at", updatable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;
    @UpdateTimestamp @Column(name = "updated_at")
    @Setter(AccessLevel.NONE)
    private LocalDateTime updatedAt;

    public Medicamento() {}
}
