package com.soporte.sistema_soporte.ejercicio3.controller;

import com.soporte.sistema_soporte.ejercicio3.dto.ConflictoNegocioException;
import com.soporte.sistema_soporte.ejercicio3.entity.Cliente;
import com.soporte.sistema_soporte.ejercicio3.entity.Tecnico;
import com.soporte.sistema_soporte.ejercicio3.service.ClienteService;
import com.soporte.sistema_soporte.ejercicio3.service.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ClienteTecnicoWebController {

    private final ClienteService clienteService;
    private final TecnicoService tecnicoService;

    public ClienteTecnicoWebController(ClienteService clienteService, TecnicoService tecnicoService) {
        this.clienteService = clienteService;
        this.tecnicoService = tecnicoService;
    }

    // --- CLIENTES ---
    @GetMapping("/clientes")
    public String listarClientes(@RequestParam(required = false) Long editarId, Model model) {
        model.addAttribute("clientes", clienteService.listarTodos());
        model.addAttribute("clienteForm", editarId != null ? clienteService.buscarPorId(editarId) : new Cliente());
        model.addAttribute("tiposCliente", Cliente.TipoCliente.values());
        return "clientes";
    }

    @PostMapping("/clientes/guardar")
    public String guardarCliente(@Valid @ModelAttribute("clienteForm") Cliente cliente,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (result.hasErrors()) {
            model.addAttribute("clientes", clienteService.listarTodos());
            model.addAttribute("tiposCliente", Cliente.TipoCliente.values());
            return "clientes";
        }
        try {
            clienteService.guardar(cliente);
            redirectAttributes.addFlashAttribute("exito", "Cliente guardado correctamente.");
        } catch (ConflictoNegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/clientes";
    }

    @PostMapping("/clientes/eliminar/{id}")
    public String eliminarCliente(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clienteService.eliminar(id);
            redirectAttributes.addFlashAttribute("exito", "Cliente eliminado.");
        } catch (ConflictoNegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/clientes";
    }

    // --- TÉCNICOS ---
    @GetMapping("/tecnicos")
    public String listarTecnicos(@RequestParam(required = false) Long editarId, Model model) {
        model.addAttribute("tecnicos", tecnicoService.listarTodos());
        model.addAttribute("tecnicoForm", editarId != null ? tecnicoService.buscarPorId(editarId) : new Tecnico());
        model.addAttribute("especialidades", Tecnico.Especialidad.values());
        return "tecnicos";
    }

    @PostMapping("/tecnicos/guardar")
    public String guardarTecnico(@Valid @ModelAttribute("tecnicoForm") Tecnico tecnico,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (result.hasErrors()) {
            model.addAttribute("tecnicos", tecnicoService.listarTodos());
            model.addAttribute("especialidades", Tecnico.Especialidad.values());
            return "tecnicos";
        }
        tecnicoService.guardar(tecnico);
        redirectAttributes.addFlashAttribute("exito", "Técnico guardado correctamente.");
        return "redirect:/tecnicos";
    }

    @PostMapping("/tecnicos/eliminar/{id}")
    public String eliminarTecnico(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            tecnicoService.eliminar(id);
            redirectAttributes.addFlashAttribute("exito", "Técnico eliminado.");
        } catch (ConflictoNegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/tecnicos";
    }
}