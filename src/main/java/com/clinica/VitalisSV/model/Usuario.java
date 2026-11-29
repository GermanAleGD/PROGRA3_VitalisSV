package com.clinica.VitalisSV.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "usuarios")
@Getter @Setter @NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String correo;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    /** Solo para usuarios con rol PACIENTE. */
    @Column(name = "paciente_id")
    private Long pacienteId;

    /** Solo para usuarios con rol MEDICO. */
    @Column(name = "medico_id")
    private Long medicoId;
}
