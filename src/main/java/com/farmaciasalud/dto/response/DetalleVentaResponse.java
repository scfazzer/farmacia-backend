package com.farmaciasalud.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DetalleVentaResponse {
    private Long id;
    private Long medicamentoId;
    private String medicamentoNombre;
    private String medicamentoPresentacion;
    private Integer cantidad;
    private Double precioUnitario;
    private Double subtotal;

    public DetalleVentaResponse() {}
}
