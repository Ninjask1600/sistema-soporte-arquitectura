package com.soporte.sistema_soporte.ejercicio3.service;

import com.soporte.ejercicio1.dominio.TipoServicio;
import com.soporte.sistema_soporte.ejercicio3.dto.ConflictoNegocioException;
import com.soporte.sistema_soporte.ejercicio3.entity.Tecnico;
import com.soporte.sistema_soporte.ejercicio3.repository.SolicitudRepository;
import com.soporte.sistema_soporte.ejercicio3.repository.TecnicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TecnicoService {

    private final TecnicoRepository tecnicoRepository;
    private final SolicitudRepository solicitudRepository;

    public TecnicoService(TecnicoRepository tecnicoRepository, SolicitudRepository solicitudRepository) {
        this.tecnicoRepository = tecnicoRepository;
        this.solicitudRepository = solicitudRepository;
    }

    public List<Tecnico> listarTodos() {
        return tecnicoRepository.findAll();
    }

    public List<Tecnico> listarCompatiblesActivos(TipoServicio tipo) {
        List<Tecnico.Especialidad> permitidas = List.of(
            Tecnico.Especialidad.valueOf(tipo.name()),
            Tecnico.Especialidad.AMBAS
        );
        return tecnicoRepository.findByActivoTrueAndEspecialidadIn(permitidas);
    }

    public Tecnico buscarPorId(Long id) {
        return tecnicoRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Técnico no encontrado con ID: " + id));
    }

    @Transactional
    public Tecnico guardar(Tecnico tecnico) {
        return tecnicoRepository.save(tecnico);
    }

    @Transactional
    public void eliminar(Long id) {
        Tecnico tecnico = buscarPorId(id);
        if (solicitudRepository.existsByTecnicoId(id)) {
            throw new ConflictoNegocioException("No se puede eliminar al técnico '" + tecnico.getNombre() + "' porque tiene solicitudes vinculadas.");
        }
        tecnicoRepository.delete(tecnico);
    }
}