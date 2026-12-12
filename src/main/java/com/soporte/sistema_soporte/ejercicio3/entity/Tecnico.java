package com.soporte.sistema_soporte.ejercicio3.entity;

import com.soporte.ejercicio1.dominio.TipoServicio;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "tecnicos")
public class Tecnico {

    public enum Especialidad {
        SOFTWARE, HARDWARE, AMBAS
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del técnico es obligatorio")
    @Column(nullable = false, length = 120)
    private String nombre;

    @NotNull(message = "La especialidad es obligatoria")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Especialidad especialidad;

    @Column(nullable = false)
    private boolean activo = true;

    public Tecnico() {}

    public Tecnico(String nombre, Especialidad especialidad, boolean activo) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.activo = activo;
    }

    public boolean esCompatibleCon(TipoServicio tipoServicio) {
        if (this.especialidad == Especialidad.AMBAS) return true;
        return this.especialidad.name().equals(tipoServicio.name());
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Especialidad getEspecialidad() { return especialidad; }
    public void setEspecialidad(Especialidad especialidad) { this.especialidad = especialidad; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}