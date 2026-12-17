package com.farmaciasalud.dto.request;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Getter
@Setter
public class ClienteRequest {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 150, message = "El nombre debe tener entre 2 y 150 caracteres")
    private String nombre;

    @NotBlank(message = "El DNI es obligatorio")
    @Pattern(regexp = "\\d{8}", message = "El DNI debe tener exactamente 8 dígitos numéricos")
    private String dni;

    @Size(max = 20)
    private String telefono;

    @Email(message = "El email no tiene un formato válido")
    @Size(max = 120)
    private String email;

    @Size(max = 200)
    private String direccion;

    private LocalDate fechaNacimiento;

    public ClienteRequest() {}
}
