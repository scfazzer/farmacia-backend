package com.farmaciasalud.dto.response;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class ClienteResponse {
    private Long id;
    private String nombre;
    private String dni;
    private String telefono;
    private String email;
    private String direccion;
    private LocalDate fechaNacimiento;
    private Boolean activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ClienteResponse() {}
}
