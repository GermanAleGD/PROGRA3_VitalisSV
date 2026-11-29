package com.clinica.VitalisSV.controller.web;

import com.clinica.VitalisSV.dto.CitaResponse;
import com.clinica.VitalisSV.model.Cita;
import com.clinica.VitalisSV.model.Rol;
import com.clinica.VitalisSV.model.Usuario;
import com.clinica.VitalisSV.repository.UsuarioRepository;
import com.clinica.VitalisSV.service.AgendaService;
import com.clinica.VitalisSV.service.CitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/app")
@RequiredArgsConstructor
public class PanelController {

    private final UsuarioRepository usuarioRepository;
    private final AgendaService agendaService;
    private final CitaService citaService;

    @GetMapping
    public String panel(Principal principal, Model model) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));

        List<Cita> citas;
        String titulo;
        String etiqueta;
        String vacio;
        if (usuario.getRol() == Rol.PACIENTE) {
            etiqueta = "paciente";
            titulo = "Mis citas";
            vacio = "Todavía no tienes citas. Cuando la clínica agende una, aparecerá aquí.";
            citas = usuario.getPacienteId() == null
                    ? List.of() : agendaService.historialDePaciente(usuario.getPacienteId());
        } else if (usuario.getRol() == Rol.MEDICO) {
            etiqueta = "médico";
            titulo = "Mi agenda de hoy";
            vacio = "No tienes citas agendadas para hoy.";
            citas = usuario.getMedicoId() == null
                    ? List.of() : agendaService.agendaDeMedico(usuario.getMedicoId(), LocalDate.now());
        } else {
            etiqueta = "administrador";
            titulo = "Todas las citas";
            vacio = "Aún no hay citas registradas.";
            citas = citaService.listar();
        }

        model.addAttribute("correo", usuario.getCorreo());
        model.addAttribute("etiqueta", etiqueta);
        model.addAttribute("titulo", titulo);
        model.addAttribute("vacio", vacio);
        model.addAttribute("mostrarPaciente", usuario.getRol() != Rol.PACIENTE);
        model.addAttribute("mostrarMedico", usuario.getRol() != Rol.MEDICO);
        model.addAttribute("citas", citas.stream().map(CitaResponse::from).toList());
        return "panel";
    }
}
