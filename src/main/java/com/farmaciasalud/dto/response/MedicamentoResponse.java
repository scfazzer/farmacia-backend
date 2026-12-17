package com.farmaciasalud.dto.response;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class MedicamentoResponse {
    private Long id;
    private String nombre;
    private String principioActivo;
    private String presentacion;
    private String concentracion;
    private Double precioVenta;
    private Double precioCompra;
    private Integer stock;
    private Integer stockMinimo;
    private Boolean stockBajo;
    private LocalDate fechaVencimiento;
    private Boolean requiereReceta;
    private Boolean activo;
    private Long categoriaId;
    private String categoriaNombre;
    private Long proveedorId;
    private String proveedorNombre;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MedicamentoResponse() {}
}
