package com.farmaciasalud.dto.request;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.*;

@Getter
@Setter
public class ProveedorRequest {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150)
    private String nombre;

    @NotBlank(message = "El RUC es obligatorio")
    @Pattern(regexp = "\\d{11}", message = "El RUC debe tener exactamente 11 dígitos numéricos")
    private String ruc;

    @Size(max = 200)
    private String direccion;

    @Size(max = 20)
    private String telefono;

    @Email(message = "El email no tiene un formato válido")
    @Size(max = 120)
    private String email;

    public ProveedorRequest() {}
}
