package com.soporte.sistema_soporte.ejercicio3.service;

import com.soporte.sistema_soporte.ejercicio3.dto.ConflictoNegocioException;
import com.soporte.sistema_soporte.ejercicio3.entity.Cliente;
import com.soporte.sistema_soporte.ejercicio3.repository.ClienteRepository;
import com.soporte.sistema_soporte.ejercicio3.repository.SolicitudRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final SolicitudRepository solicitudRepository;

    public ClienteService(ClienteRepository clienteRepository, SolicitudRepository solicitudRepository) {
        this.clienteRepository = clienteRepository;
        this.solicitudRepository = solicitudRepository;
    }

    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado con ID: " + id));
    }

    @Transactional
    public Cliente guardar(Cliente cliente) {
        String docLimpio = cliente.getDocumento().trim();
        cliente.setDocumento(docLimpio);

        if (cliente.getId() == null) {
            if (clienteRepository.existsByDocumento(docLimpio)) {
                throw new ConflictoNegocioException("Ya existe un cliente registrado con el documento: " + docLimpio);
            }
        } else {
            if (clienteRepository.existsByDocumentoAndIdNot(docLimpio, cliente.getId())) {
                throw new ConflictoNegocioException("Otro cliente ya utiliza el documento: " + docLimpio);
            }
        }
        return clienteRepository.save(cliente);
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = buscarPorId(id);
        if (solicitudRepository.existsByClienteId(id)) {
            throw new ConflictoNegocioException("No se puede eliminar al cliente '" + cliente.getNombre() + "' porque tiene solicitudes vinculadas.");
        }
        clienteRepository.delete(cliente);
    }
}