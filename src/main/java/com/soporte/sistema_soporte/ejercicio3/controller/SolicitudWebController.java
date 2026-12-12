package com.soporte.sistema_soporte.ejercicio3.controller;

import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.ejercicio1.dominio.TipoServicio;
import com.soporte.sistema_soporte.ejercicio3.dto.ConflictoNegocioException;
import com.soporte.sistema_soporte.ejercicio3.dto.SolicitudRegistroForm;
import com.soporte.sistema_soporte.ejercicio3.dto.TransicionForm;
import com.soporte.sistema_soporte.ejercicio3.entity.Solicitud;
import com.soporte.sistema_soporte.ejercicio3.service.ClienteService;
import com.soporte.sistema_soporte.ejercicio3.service.SolicitudService;
import com.soporte.sistema_soporte.ejercicio3.service.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/solicitudes")
public class SolicitudWebController {

    private final SolicitudService solicitudService;
    private final ClienteService clienteService;
    private final TecnicoService tecnicoService;

    public SolicitudWebController(SolicitudService solicitudService,
                                  ClienteService clienteService,
                                  TecnicoService tecnicoService) {
        this.solicitudService = solicitudService;
        this.clienteService = clienteService;
        this.tecnicoService = tecnicoService;
    }

    @GetMapping
    public String listarSolicitudes(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) PrioridadSolicitud prioridad,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Solicitud> pagina = solicitudService.buscarPaginado(estado, prioridad, tecnicoId, clienteId, fechaDesde, fechaHasta, page, 10);

        model.addAttribute("pagina", pagina);
        model.addAttribute("solicitudForm", new SolicitudRegistroForm());
        model.addAttribute("clientes", clienteService.listarTodos());
        model.addAttribute("tecnicos", tecnicoService.listarTodos());
        model.addAttribute("estados", List.of("REGISTRADA", "ASIGNADA", "EN_ATENCION", "EN_ESPERA", "RESUELTA", "CANCELADA"));
        model.addAttribute("prioridades", PrioridadSolicitud.values());
        model.addAttribute("tiposServicio", TipoServicio.values());

        // Conservar valores de filtros en vista
        model.addAttribute("fEstado", estado);
        model.addAttribute("fPrioridad", prioridad);
        model.addAttribute("fTecnicoId", tecnicoId);
        model.addAttribute("fClienteId", clienteId);
        model.addAttribute("fFechaDesde", fechaDesde);
        model.addAttribute("fFechaHasta", fechaHasta);

        return "solicitudes";
    }

    @PostMapping("/registrar")
    public String registrar(@Valid @ModelAttribute("solicitudForm") SolicitudRegistroForm form,
                            BindingResult result,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Verifique los datos de la solicitud (1 a 10 equipos, cliente y tipo obligatorios).");
            return "redirect:/solicitudes";
        }
        try {
            Solicitud creada = solicitudService.registrarSolicitud(form);
            redirectAttributes.addFlashAttribute("exito", "Solicitud " + creada.getCodigo() + " registrada. Costo: S/ " + creada.getCostoTotal());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/solicitudes";
    }

    @GetMapping("/{id}")
    public String verDetalle(@PathVariable Long id, Model model) {
        Solicitud solicitud = solicitudService.buscarPorId(id);
        TransicionForm transicionForm = new TransicionForm();
        transicionForm.setVersion(solicitud.getVersion());

        model.addAttribute("solicitud", solicitud);
        model.addAttribute("historial", solicitudService.obtenerHistorial(id));
        model.addAttribute("tecnicosCompatibles", tecnicoService.listarCompatiblesActivos(solicitud.getTipo()));
        model.addAttribute("todosTecnicos", tecnicoService.listarTodos());
        model.addAttribute("transicionForm", transicionForm);
        return "solicitud-detalle";
    }

    @PostMapping("/{id}/transicion")
    public String ejecutarTransicion(@PathVariable Long id,
                                     @ModelAttribute("transicionForm") TransicionForm form,
                                     RedirectAttributes redirectAttributes) {
        try {
            Solicitud actualizada = solicitudService.cambiarEstado(id, form);
            redirectAttributes.addFlashAttribute("exito", "Estado actualizado a " + actualizada.getEstado() + " (v" + actualizada.getVersion() + ").");
        } catch (ConflictoNegocioException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/solicitudes/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            solicitudService.eliminarSolicitud(id);
            redirectAttributes.addFlashAttribute("exito", "Solicitud eliminada correctamente.");
        } catch (ConflictoNegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/solicitudes";
    }
}