package com.clinica.VitalisSV.service;

import com.clinica.VitalisSV.dto.PacienteRequest;
import com.clinica.VitalisSV.dto.RegistroForm;
import com.clinica.VitalisSV.exception.ReglaNegocioException;
import com.clinica.VitalisSV.model.Paciente;
import com.clinica.VitalisSV.model.Rol;
import com.clinica.VitalisSV.model.Usuario;
import com.clinica.VitalisSV.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegistroService {

    private final PacienteService pacienteService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    /** Crea el paciente y su cuenta de acceso (rol PACIENTE). */
    @Transactional
    public void registrarPaciente(RegistroForm form) {
        String correo = form.getCorreo().trim();
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ReglaNegocioException("Ya existe una cuenta con ese correo. Inicia sesión o usa otro correo.");
        }
        Paciente paciente = pacienteService.crear(new PacienteRequest(
                form.getNombre(), form.getApellido(), form.getDocumento(),
                correo, form.getTelefono(), form.getFechaNacimiento()));

        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        usuario.setRol(Rol.PACIENTE);
        usuario.setPacienteId(paciente.getId());
        usuarioRepository.save(usuario);
    }
}
