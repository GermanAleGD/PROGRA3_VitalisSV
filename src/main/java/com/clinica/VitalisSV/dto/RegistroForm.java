package com.clinica.VitalisSV.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor
public class RegistroForm {

    @NotBlank(message = "Escribe tu nombre.")
    @Size(max = 100, message = "Usa como máximo 100 caracteres.")
    private String nombre;

    @NotBlank(message = "Escribe tu apellido.")
    @Size(max = 100, message = "Usa como máximo 100 caracteres.")
    private String apellido;

    @NotBlank(message = "Escribe tu documento de identidad.")
    @Size(max = 30, message = "Usa como máximo 30 caracteres.")
    private String documento;

    @NotBlank(message = "Escribe tu correo.")
    @Email(message = "Revisa el correo: debe tener el formato nombre@dominio.")
    @Size(max = 150, message = "Usa como máximo 150 caracteres.")
    private String correo;

    @Size(max = 30, message = "Usa como máximo 30 caracteres.")
    private String telefono;

    @Past(message = "La fecha de nacimiento debe ser anterior a hoy.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaNacimiento;

    @NotBlank(message = "Escribe una contraseña.")
    @Size(min = 8, max = 72, message = "Usa entre 8 y 72 caracteres.")
    private String password;

    @NotBlank(message = "Escribe de nuevo la contraseña.")
    private String confirmar;
}
