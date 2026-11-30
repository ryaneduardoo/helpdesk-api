package com.ryan.helpdesk.service;

import com.ryan.helpdesk.model.Usuario;
import com.ryan.helpdesk.repository.ChamadoRepository;
import com.ryan.helpdesk.repository.UsuarioRepository;
import com.ryan.helpdesk.service.exceptions.DataIntegrityViolationException;
import com.ryan.helpdesk.service.exceptions.ObjectNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repository;

    @Autowired
    private PasswordEncoder encoder;

    public Usuario findById(Long id) {
        Optional<Usuario> obj = repository.findByIdAndAtivoTrue(id);
        Usuario usuario = obj.orElseThrow(() -> new ObjectNotFoundException("Usuário não encontrado! Id: " + id));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String emailLogado = auth.getName();

        boolean isAdminOuTecnico = false;
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (authority.getAuthority().equals("ROLE_ADMIN") || authority.getAuthority().equals("ROLE_TECNICO")) {
                isAdminOuTecnico = true;
                break;
            }
        }

        if (!isAdminOuTecnico && !usuario.getEmail().equals(emailLogado)) {
            throw new AccessDeniedException("Acesso negado! Você só pode visualizar o seu próprio perfil.");
        }

        return usuario;
    }

    public Usuario findByIdInterno(Long id) {
        Optional<Usuario> obj = repository.findByIdAndAtivoTrue(id);
        return obj.orElseThrow(() -> new ObjectNotFoundException("Usuário não encontrado! Id: " + id));
    }

    public List<Usuario> findAll() {
        return repository.findAllByAtivoTrue();
    }

    public Usuario create(Usuario obj) {
        obj.setId(null);
        validaPorEmail(obj);
        obj.setSenha(encoder.encode(obj.getSenha()));
        obj.setAtivo(true);
        return repository.save(obj);
    }

    public Usuario update(Long id, Usuario obj) {
        obj.setId(id);
        Usuario oldObj = findById(id);
        validaPorEmail(obj);

        if (!obj.getSenha().equals(oldObj.getSenha())) {
            obj.setSenha(encoder.encode(obj.getSenha()));
        }

        obj.setAtivo(oldObj.getAtivo());

        return repository.save(obj);
    }

    public void delete(Long id) {
        Usuario obj = findById(id);
        obj.setAtivo(false);
        repository.save(obj);
    }

    private void validaPorEmail(Usuario obj){
      Optional<Usuario> usuarioExistente = repository.findByEmail(obj.getEmail());
      if(usuarioExistente.isPresent() && !usuarioExistente.get().getId().equals(obj.getId())){
          throw new DataIntegrityViolationException("E-mail já cadastrado no sistema!");
        }
    }
}