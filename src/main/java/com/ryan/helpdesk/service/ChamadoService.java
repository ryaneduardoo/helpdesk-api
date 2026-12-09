package com.ryan.helpdesk.service;

import com.ryan.helpdesk.dto.ChamadoDTO;
import com.ryan.helpdesk.model.*;
import com.ryan.helpdesk.repository.ChamadoRepository;
import com.ryan.helpdesk.service.exceptions.DataIntegrityViolationException;
import com.ryan.helpdesk.service.exceptions.ObjectNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChamadoService {

    @Autowired
    private ChamadoRepository repository;

    @Autowired
    private UsuarioService usuarioService;

    public ChamadoDTO findById(Long id) {
        Chamado obj = repository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Chamado não encontrado! Id: " + id));

        if (!isAdminOuTecnico() && !obj.getCliente().getEmail().equals(getEmailLogado())) {
            throw new AccessDeniedException("Acesso negado! Você só pode visualizar seus próprios chamados.");
        }

        return new ChamadoDTO(obj);
    }

    public ChamadoDTO create(ChamadoDTO dto) {
        Usuario cliente = usuarioService.findByIdInterno(dto.getCliente());

        if (!isAdminOuTecnico() && !cliente.getEmail().equals(getEmailLogado())) {
            throw new AccessDeniedException("Acesso negado! Você só pode abrir chamados para o seu próprio usuário.");
        }

        Chamado novoChamado = new Chamado();
        novoChamado.setTitulo(dto.getTitulo());
        novoChamado.setDescricao(dto.getDescricao());

        novoChamado.setStatus(Status.toEnum(dto.getStatus()));
        if (novoChamado.getStatus().equals(Status.RESOLVIDO)) {
            novoChamado.setDataFechamento(LocalDateTime.now());
        } else {
            novoChamado.setDataFechamento(null);
        }

        novoChamado.setPrioridade(Prioridade.toEnum(dto.getPrioridade()));
        novoChamado.setCliente(cliente);

        Usuario tecnico = usuarioService.findByIdInterno(dto.getTecnico());
        if (!tecnico.getPerfis().contains(Perfil.TECNICO) && !tecnico.getPerfis().contains(Perfil.ADMIN)) {
            throw new DataIntegrityViolationException("O usuário informado não possui perfil de técnico!");
        }
        novoChamado.setTecnico(tecnico);

        novoChamado.setDataCriacao(LocalDateTime.now());
        Chamado chamadoSalvo = repository.save(novoChamado);
        return new ChamadoDTO(chamadoSalvo);
    }

    public List<ChamadoDTO> findAll() {
        List<Chamado> list;
        if (isAdminOuTecnico()) {
            list = repository.findAll();
        } else {
            list = repository.findByClienteEmail(getEmailLogado());
        }
        return list.stream().map(ChamadoDTO::new).collect(Collectors.toList());
    }

    public ChamadoDTO update(Long id, ChamadoDTO obj) {
        Chamado entity = repository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Chamado não encontrado! Id: " + id));

        boolean isAdminOuTecnico = isAdminOuTecnico();

        if (!isAdminOuTecnico && !entity.getCliente().getEmail().equals(getEmailLogado())) {
            throw new AccessDeniedException("Acesso negado! Você só pode atualizar seus próprios chamados.");
        }

        entity.setTitulo(obj.getTitulo());
        entity.setDescricao(obj.getDescricao());

        if (isAdminOuTecnico) {
            entity.setStatus(Status.toEnum(obj.getStatus()));
            entity.setPrioridade(Prioridade.toEnum(obj.getPrioridade()));

            if (entity.getStatus().equals(Status.RESOLVIDO)) {
                entity.setDataFechamento(LocalDateTime.now());
            } else {
                entity.setDataFechamento(null);
            }

            Usuario tecnico = usuarioService.findByIdInterno(obj.getTecnico());
            if (!tecnico.getPerfis().contains(Perfil.TECNICO) && !tecnico.getPerfis().contains(Perfil.ADMIN)) {
                throw new DataIntegrityViolationException("O usuário informado não possui perfil de técnico!");
            }
            entity.setTecnico(tecnico);
        }

        return new ChamadoDTO(repository.save(entity));
    }

    public void delete(Long id) {
        findById(id);
        repository.deleteById(id);
    }

    private String getEmailLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }

    private boolean isAdminOuTecnico() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (authority.getAuthority().equals("ROLE_ADMIN") || authority.getAuthority().equals("ROLE_TECNICO")) {
                return true;
            }
        }
        return false;
    }
}