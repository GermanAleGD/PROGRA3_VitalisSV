package com.clinica.VitalisSV.controller.web;

import com.clinica.VitalisSV.dto.RegistroForm;
import com.clinica.VitalisSV.exception.ReglaNegocioException;
import com.clinica.VitalisSV.service.RegistroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Objects;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final RegistroService registroService;

    @GetMapping("/")
    public String inicio(Principal principal, Model model) {
        model.addAttribute("correo", principal != null ? principal.getName() : null);
        return "inicio";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("form", new RegistroForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("form") RegistroForm form,
                            BindingResult resultado,
                            RedirectAttributes redirect) {
        if (!Objects.equals(form.getPassword(), form.getConfirmar())) {
            resultado.rejectValue("confirmar", "no.coincide",
                    "Las contraseñas no coinciden. Escríbela de nuevo.");
        }
        if (resultado.hasErrors()) {
            return "registro";
        }
        try {
            registroService.registrarPaciente(form);
        } catch (ReglaNegocioException ex) {
            resultado.reject("regla", ex.getMessage());
            return "registro";
        }
        redirect.addFlashAttribute("registrado", true);
        return "redirect:/login";
    }
}
