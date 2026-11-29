CREATE TABLE usuarios (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    correo         VARCHAR(150) NOT NULL UNIQUE,
    password_hash  VARCHAR(100) NOT NULL,
    rol            VARCHAR(20) NOT NULL,
    paciente_id    BIGINT NULL,
    medico_id      BIGINT NULL,
    FOREIGN KEY (paciente_id) REFERENCES pacientes(id),
    FOREIGN KEY (medico_id) REFERENCES medicos(id),
    CONSTRAINT chk_rol CHECK (rol IN ('ADMIN','MEDICO','PACIENTE'))
) ENGINE=InnoDB;
