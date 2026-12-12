package com.soporte.ejercicio2.dominio;

import com.soporte.ejercicio1.dominio.DesgloseCosto;
import com.soporte.ejercicio1.dominio.PrioridadSolicitud;
import com.soporte.ejercicio1.dominio.TipoServicio;
import com.soporte.ejercicio1.servicio.CalculadoraTarifaService;
import com.soporte.ejercicio2.observer.EventoTransicion;
import com.soporte.ejercicio2.observer.TransicionObserver;
import com.soporte.ejercicio2.state.EstadoRegistrada;
import com.soporte.ejercicio2.state.EstadoSolicitud;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

public class SolicitudAtencion {

    private final String id;
    private final String correoCliente;
    private final DesgloseCosto desgloseCosto;
    private EstadoSolicitud estadoActual;
    private String tecnicoAsignado;
    private String diagnosticoFinal;

    // LinkedHashSet garantiza orden y evita duplicación de suscriptores/eventos
    private final Set<TransicionObserver> observadores = new LinkedHashSet<>();

    public SolicitudAtencion(String id, String correoCliente,
                             TipoServicio tipoServicio, int cantidadEquipos,
                             PrioridadSolicitud prioridad, boolean esCorporativo,
                             CalculadoraTarifaService calculadora) {
        this.id = id;
        this.correoCliente = correoCliente;
        this.desgloseCosto = calculadora.calcular(tipoServicio, cantidadEquipos, prioridad, esCorporativo);
        this.estadoActual = new EstadoRegistrada();
    }

    public void suscribir(TransicionObserver observer) {
        if (observer != null) {
            observadores.add(observer);
        }
    }

    public void desuscribir(TransicionObserver observer) {
        observadores.remove(observer);
    }

    // Delegación de acciones al estado actual
    public void asignar(String tecnico) {
        estadoActual.asignar(this, tecnico);
    }

    public void iniciarAtencion() {
        estadoActual.iniciarAtencion(this);
    }

    public void ponerEnEspera(String motivo) {
        estadoActual.ponerEnEspera(this, motivo);
    }

    public void reanudarAtencion(String observacion) {
        estadoActual.reanudarAtencion(this, observacion);
    }

    public void resolver(String diagnostico) {
        estadoActual.resolver(this, diagnostico);
    }

    public void cancelar(String motivo) {
        estadoActual.cancelar(this, motivo);
    }

    // Método invocado por los estados concretos solo cuando la transición es válida
    public void cambiarEstado(EstadoSolicitud nuevoEstado, String detalle) {
        String estadoAnterior = this.estadoActual.getNombre();
        this.estadoActual = nuevoEstado;

        EventoTransicion evento = new EventoTransicion(
            this.id,
            this.correoCliente,
            estadoAnterior,
            nuevoEstado.getNombre(),
            detalle,
            LocalDateTime.now()
        );

        for (TransicionObserver obs : observadores) {
            obs.alCambiarEstado(evento);
        }
    }

    public String getId() { return id; }
    public String getCorreoCliente() { return correoCliente; }
    public DesgloseCosto getDesgloseCosto() { return desgloseCosto; }
    public String getEstadoNombre() { return estadoActual.getNombre(); }
    public String getTecnicoAsignado() { return tecnicoAsignado; }
    public void setTecnicoAsignado(String tecnicoAsignado) { this.tecnicoAsignado = tecnicoAsignado; }
    public String getDiagnosticoFinal() { return diagnosticoFinal; }
    public void setDiagnosticoFinal(String diagnosticoFinal) { this.diagnosticoFinal = diagnosticoFinal; }
}