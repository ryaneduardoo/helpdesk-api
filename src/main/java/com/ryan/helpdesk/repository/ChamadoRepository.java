package com.ryan.helpdesk.repository;

import com.ryan.helpdesk.model.Chamado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {
    boolean existsByTecnicoIdOrClienteId(Long tecnicoId, Long clienteId);
    List<Chamado> findByClienteEmail(String email);
}
