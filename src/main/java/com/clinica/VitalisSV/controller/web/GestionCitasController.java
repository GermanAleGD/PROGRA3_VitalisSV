
package com.clinica.VitalisSV.controller.web;

import com.clinica.VitalisSV.dto.CitaResponse;
import com.clinica.VitalisSV.exception.ReglaNegocioException;
import com.clinica.VitalisSV.model.Cita;
import com.clinica.VitalisSV.model.Rol;
import com.clinica.VitalisSV.model.Usuario;
import com.clinica.VitalisSV.repository.MedicoRepository;
import com.clinica.VitalisSV.repository.PacienteRepository;
import com.clinica.VitalisSV.repository.UsuarioRepository;
import com.clinica.VitalisSV.service.AgendaService;
import com.clinica.VitalisSV.service.CitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/app/citas")
@RequiredArgsConstructor
public class GestionCitasController {

    private final CitaService citaService;
    private final AgendaService agendaService;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public String gestionar(Principal principal, Model model) {

        Usuario usuario = usuarioRepository
                .findByCorreoIgnoreCase(principal.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Usuario no encontrado"));

        Rol rol = usuario.getRol();

        List<Cita> citas;
        String titulo;
        String mensajeVacio;

        if (rol == Rol.ADMIN) {

            citas = citaService.listar();
            titulo = "Todas las citas";
            mensajeVacio = "Todavía no hay citas registradas.";

            // Los catálogos completos solo se entregan al administrador.
            model.addAttribute("pacientes", pacienteRepository.findAll());
            model.addAttribute("medicos", medicoRepository.findAll());

        } else if (rol == Rol.MEDICO) {

            titulo = "Mi agenda de citas";

            if (usuario.getMedicoId() == null) {
                citas = List.of();
                mensajeVacio =
                        "Tu cuenta todavía no está vinculada a un médico.";
            } else {
                citas = agendaService.agendaDeMedico(
                        usuario.getMedicoId(), null);

                mensajeVacio = "No tienes citas asignadas.";
            }

        } else if (rol == Rol.PACIENTE) {

            titulo = "Mis citas";

            if (usuario.getPacienteId() == null) {
                citas = List.of();
                mensajeVacio =
                        "Tu cuenta todavía no está vinculada a un paciente.";
            } else {
                citas = agendaService.historialDePaciente(
                        usuario.getPacienteId());

                mensajeVacio = "Todavía no tienes citas registradas.";
            }

        } else {
            throw new ReglaNegocioException(
                    "No tienes permisos para consultar las citas.");
        }

        model.addAttribute("correo", usuario.getCorreo());
        model.addAttribute("rol", rol);
        model.addAttribute("tituloListado", titulo);
        model.addAttribute("mensajeVacio", mensajeVacio);

        model.addAttribute("citas",
                citas.stream()
                        .map(CitaResponse::from)
                        .toList());

        model.addAttribute("puedeAgendar", rol == Rol.ADMIN);
        model.addAttribute("puedeCancelar", rol == Rol.ADMIN);

        return "gestionar-citas";
    }

    @PostMapping("/agendar")
    public String agendar(
            @RequestParam Long pacienteId,
            @RequestParam Long medicoId,
            @RequestParam
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
            LocalDateTime inicio,
            @RequestParam
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
            LocalDateTime fin,
            @RequestParam(required = false) String motivo,
            Principal principal,
            RedirectAttributes redirect) {

        try {
            verificarAdministrador(principal);

            citaService.agendar(
                    pacienteId,
                    medicoId,
                    inicio,
                    fin,
                    motivo
            );

            redirect.addFlashAttribute(
                    "exito", "La cita se ha registrado correctamente.");

        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());

        } catch (Exception ex) {
            redirect.addFlashAttribute(
                    "error",
                    "No fue posible registrar la cita. Verifica los datos.");
        }

        return "redirect:/app/citas";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirect) {

        try {
            verificarAdministrador(principal);

            citaService.cancelar(id);

            redirect.addFlashAttribute(
                    "exito", "La cita se canceló correctamente.");

        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());

        } catch (Exception ex) {
            redirect.addFlashAttribute(
                    "error", "No fue posible cancelar la cita.");
        }

        return "redirect:/app/citas";
    }

    private void verificarAdministrador(Principal principal) {

        Usuario usuario = usuarioRepository
                .findByCorreoIgnoreCase(principal.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Usuario no encontrado"));

        if (usuario.getRol() != Rol.ADMIN) {
            throw new ReglaNegocioException(
                    "No tienes permisos para realizar esta operación.");
        }
    }
}

