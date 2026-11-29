package com.clinica.VitalisSV.config;

import com.clinica.VitalisSV.model.Medico;
import com.clinica.VitalisSV.model.Paciente;
import com.clinica.VitalisSV.model.Rol;
import com.clinica.VitalisSV.model.Usuario;
import com.clinica.VitalisSV.repository.MedicoRepository;
import com.clinica.VitalisSV.repository.PacienteRepository;
import com.clinica.VitalisSV.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Crea usuarios de demostracion si la tabla esta vacia. Solo para desarrollo. */
@Component
@RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${vitalis.demo.usuarios:true}")
    private boolean crearUsuariosDemo;

    @Value("${vitalis.demo.password:Vitalis2026}")
    private String passwordDemo;

    @Override
    public void run(String... args) {
        if (!crearUsuariosDemo || usuarioRepository.count() > 0) {
            return;
        }
        crear("admin@vitalis.test", Rol.ADMIN, null, null);

        Long medicoId = medicoRepository.findAll().stream()
                .filter(m -> "ana.ramirez@vitalis.test".equalsIgnoreCase(m.getCorreo()))
                .map(Medico::getId).findFirst().orElse(null);
        if (medicoId != null) {
            crear("ana.ramirez@vitalis.test", Rol.MEDICO, null, medicoId);
        }

        Long pacienteId = pacienteRepository.findAll().stream()
                .filter(p -> "10000001".equals(p.getDocumento()))
                .map(Paciente::getId).findFirst().orElse(null);
        if (pacienteId != null) {
            crear("luis.mendez@correo.test", Rol.PACIENTE, pacienteId, null);
        }
    }

    private void crear(String correo, Rol rol, Long pacienteId, Long medicoId) {
        Usuario u = new Usuario();
        u.setCorreo(correo);
        u.setPasswordHash(passwordEncoder.encode(passwordDemo));
        u.setRol(rol);
        u.setPacienteId(pacienteId);
        u.setMedicoId(medicoId);
        usuarioRepository.save(u);
    }
}
