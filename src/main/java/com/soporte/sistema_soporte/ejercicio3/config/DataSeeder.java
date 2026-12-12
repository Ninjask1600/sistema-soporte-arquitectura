package com.soporte.sistema_soporte.ejercicio3.config;

import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.ejercicio1.dominio.TipoServicio;
import com.soporte.ejercicio1.servicio.CalculadoraTarifaService;
import com.soporte.sistema_soporte.ejercicio3.entity.*;
import com.soporte.sistema_soporte.ejercicio3.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ClienteRepository clienteRepository;
    private final TecnicoRepository tecnicoRepository;
    private final SolicitudRepository solicitudRepository;
    private final HistorialEstadoRepository historialRepository;

    public DataSeeder(ClienteRepository clienteRepository,
                      TecnicoRepository tecnicoRepository,
                      SolicitudRepository solicitudRepository,
                      HistorialEstadoRepository historialRepository) {
        this.clienteRepository = clienteRepository;
        this.tecnicoRepository = tecnicoRepository;
        this.solicitudRepository = solicitudRepository;
        this.historialRepository = historialRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (clienteRepository.count() > 0) {
            return; // Ya existen datos persistidos
        }

        // 1. 12 Clientes (5 corporativos, 7 regulares)
        List<Cliente> clientes = clienteRepository.saveAll(List.of(
            new Cliente("Corporación Andina S.A.C.", "20512345601", "soporte@andina.pe", Cliente.TipoCliente.CORPORATIVO),
            new Cliente("Agroexportadora del Sur S.A.", "20512345602", "ti@agrosur.pe", Cliente.TipoCliente.CORPORATIVO),
            new Cliente("Clínica Santa Rosa E.I.R.L.", "20512345603", "sistemas@clinicasantarosa.pe", Cliente.TipoCliente.CORPORATIVO),
            new Cliente("Transportes Pacífico S.A.C.", "20512345604", "it@transpacifico.pe", Cliente.TipoCliente.CORPORATIVO),
            new Cliente("Grupo Educativo San Martín", "20512345605", "redes@sanmartin.edu.pe", Cliente.TipoCliente.CORPORATIVO),
            new Cliente("Carlos Mendoza Ríos", "45128901", "cmendoza@gmail.com", Cliente.TipoCliente.REGULAR),
            new Cliente("María Fernanda Quispe", "46239012", "mquispe@hotmail.com", Cliente.TipoCliente.REGULAR),
            new Cliente("Jorge Luis Huamán", "47340123", "jhuaman@gmail.com", Cliente.TipoCliente.REGULAR),
            new Cliente("Lucía Valentina Torres", "48451234", "ltorres@outlook.com", Cliente.TipoCliente.REGULAR),
            new Cliente("Pedro Pablo Paredes", "41562345", "pparedes@gmail.com", Cliente.TipoCliente.REGULAR),
            new Cliente("Rosa Elena Salazar", "42673456", "rsalazar@yahoo.com", Cliente.TipoCliente.REGULAR),
            new Cliente("Diego Armando Castro", "43784567", "dcastro@gmail.com", Cliente.TipoCliente.REGULAR)
        ));

        // 2. 6 Técnicos (5 activos + 1 inactivo, especialidades variadas)
        List<Tecnico> tecnicos = tecnicoRepository.saveAll(List.of(
            new Tecnico("Ing. Marcos Villanueva", Tecnico.Especialidad.SOFTWARE, true),
            new Tecnico("Téc. Valeria Cárdenas", Tecnico.Especialidad.HARDWARE, true),
            new Tecnico("Ing. Ricardo Palomino", Tecnico.Especialidad.AMBAS, true),
            new Tecnico("Téc. Sofía Benavides", Tecnico.Especialidad.SOFTWARE, true),
            new Tecnico("Ing. Héctor Zambrano", Tecnico.Especialidad.HARDWARE, true),
            new Tecnico("Téc. Arturo Rojas (Inactivo)", Tecnico.Especialidad.AMBAS, false)
        ));

        // 3. 60 Solicitudes distribuidas en los 6 estados (10 por cada estado)
        CalculadoraTarifaService calc = new CalculadoraTarifaService();
        String[] estados = {"REGISTRADA", "ASIGNADA", "EN_ATENCION", "EN_ESPERA", "RESUELTA", "CANCELADA"};
        TipoServicio[] tipos = {TipoServicio.SOFTWARE, TipoServicio.HARDWARE};
        PrioridadSolicitud[] prioridades = {PrioridadSolicitud.NORMAL, PrioridadSolicitud.URGENTE, PrioridadSolicitud.CRITICA};

        List<HistorialEstado> historiales = new ArrayList<>();
        LocalDateTime baseTiempo = LocalDateTime.now().minusDays(15);

        for (int i = 1; i <= 60; i++) {
            Cliente cli = clientes.get((i - 1) % clientes.size());
            TipoServicio tipo = tipos[i % 2];
            PrioridadSolicitud prio = prioridades[i % 3];
            int equipos = (i % 10) + 1;
            String estadoObjetivo = estados[(i - 1) % 6]; // 10 solicitudes en cada uno de los 6 estados

            BigDecimal costo = calc.calcular(tipo, equipos, prio, cli.esCorporativo()).totalFinal();
            LocalDateTime fechaReg = baseTiempo.plusHours(i * 5L);

            // Elegir técnico activo compatible si el estado requiere técnico
            Tecnico tecCompatible = tecnicos.stream()
                .filter(t -> t.isActivo() && t.esCompatibleCon(tipo))
                .findFirst()
                .orElse(tecnicos.get(2));

            Solicitud sol = new Solicitud();
            sol.setCodigo(String.format("SOL-2026-%03d", i));
            sol.setCliente(cli);
            sol.setTipo(tipo);
            sol.setEquipos(equipos);
            sol.setPrioridad(prio);
            sol.setCostoTotal(costo);
            sol.setEstado(estadoObjetivo);
            sol.setFechaRegistro(fechaReg);

            if (!"REGISTRADA".equals(estadoObjetivo) && !"CANCELADA".equals(estadoObjetivo)) {
                sol.setTecnico(tecCompatible);
            }
            if ("RESUELTA".equals(estadoObjetivo)) {
                sol.setDiagnostico("Mantenimiento preventivo y correctivo completado en " + equipos + " equipo(s).");
            }

            Solicitud guardada = solicitudRepository.save(sol);

            // Generar historial cronológico coherente según el estado
            historiales.add(new HistorialEstado(guardada, null, "REGISTRADA", "Solicitud creada en sistema", fechaReg));

            if ("CANCELADA".equals(estadoObjetivo)) {
                historiales.add(new HistorialEstado(guardada, "REGISTRADA", "CANCELADA", "Cancelada por requerimiento del cliente", fechaReg.plusHours(1)));
                continue;
            }

            if (!"REGISTRADA".equals(estadoObjetivo)) {
                historiales.add(new HistorialEstado(guardada, "REGISTRADA", "ASIGNADA", "Técnico asignado: " + tecCompatible.getNombre(), fechaReg.plusHours(1)));
            }
            if (List.of("EN_ATENCION", "EN_ESPERA", "RESUELTA").contains(estadoObjetivo)) {
                historiales.add(new HistorialEstado(guardada, "ASIGNADA", "EN_ATENCION", "Atención iniciada por " + tecCompatible.getNombre(), fechaReg.plusHours(2)));
            }
            if ("EN_ESPERA".equals(estadoObjetivo)) {
                historiales.add(new HistorialEstado(guardada, "EN_ATENCION", "EN_ESPERA", "En espera de aprobación de repuestos / ventana", fechaReg.plusHours(3)));
            }
            if ("RESUELTA".equals(estadoObjetivo)) {
                historiales.add(new HistorialEstado(guardada, "EN_ATENCION", "RESUELTA", "Resuelta. Diagnóstico: " + guardada.getDiagnostico(), fechaReg.plusHours(4)));
            }
        }

        historialRepository.saveAll(historiales);
    }
}