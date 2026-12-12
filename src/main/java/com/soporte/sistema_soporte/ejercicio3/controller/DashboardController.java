package com.soporte.sistema_soporte.ejercicio3.controller;

import com.soporte.sistema_soporte.ejercicio3.service.SolicitudService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final SolicitudService solicitudService;

    public DashboardController(SolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    @GetMapping({"/", "/dashboard"})
    public String verDashboard(Model model) {
        model.addAttribute("dashboard", solicitudService.obtenerDashboard());
        return "dashboard";
    }
}