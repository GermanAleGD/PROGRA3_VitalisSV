package com.clinica.VitalisSV.service;

import com.clinica.VitalisSV.dto.PacienteRequest;
import com.clinica.VitalisSV.dto.RegistroForm;
import com.clinica.VitalisSV.exception.ReglaNegocioException;
import com.clinica.VitalisSV.model.Paciente;
import com.clinica.VitalisSV.model.Rol;
import com.clinica.VitalisSV.model.Usuario;
import com.clinica.VitalisSV.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistroServiceTest {

    @Mock private PacienteService pacienteService;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private RegistroService registroService;

    private RegistroForm formulario() {
        RegistroForm f = new RegistroForm();
        f.setNombre("Rosa");
        f.setApellido("Vega");
        f.setDocumento("555");
        f.setCorreo(" rosa@correo.test ");
        f.setPassword("Clave12345");
        f.setConfirmar("Clave12345");
        return f;
    }

    @Test
    @DisplayName("Registra un paciente y crea su cuenta con rol PACIENTE y clave cifrada")
    void registraPaciente() {
        Paciente paciente = new Paciente();
        paciente.setId(7L);
        when(usuarioRepository.existsByCorreoIgnoreCase("rosa@correo.test")).thenReturn(false);
        when(pacienteService.crear(any(PacienteRequest.class))).thenReturn(paciente);
        when(passwordEncoder.encode("Clave12345")).thenReturn("HASH");

        registroService.registrarPaciente(formulario());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertEquals("rosa@correo.test", captor.getValue().getCorreo());
        assertEquals("HASH", captor.getValue().getPasswordHash());
        assertEquals(Rol.PACIENTE, captor.getValue().getRol());
        assertEquals(7L, captor.getValue().getPacienteId());
    }

    @Test
    @DisplayName("Rechaza el registro si el correo ya tiene cuenta")
    void rechazaCorreoRepetido() {
        when(usuarioRepository.existsByCorreoIgnoreCase("rosa@correo.test")).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> registroService.registrarPaciente(formulario()));
        verifyNoInteractions(pacienteService);
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("No crea la cuenta si el documento ya existe")
    void rechazaDocumentoRepetido() {
        when(usuarioRepository.existsByCorreoIgnoreCase("rosa@correo.test")).thenReturn(false);
        when(pacienteService.crear(any(PacienteRequest.class)))
                .thenThrow(new ReglaNegocioException("Ya existe un paciente con ese documento."));

        assertThrows(ReglaNegocioException.class, () -> registroService.registrarPaciente(formulario()));
        verify(usuarioRepository, never()).save(any());
    }
}
