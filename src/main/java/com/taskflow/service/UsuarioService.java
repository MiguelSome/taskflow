package com.taskflow.service;

import com.taskflow.dto.UsuarioCreateRequest;
import com.taskflow.dto.UsuarioResponse;
import com.taskflow.entity.Rol;
import com.taskflow.entity.Usuario;
import com.taskflow.repository.RolRepository;
import com.taskflow.repository.UsuarioRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.taskflow.exception.ConflictException;
import com.taskflow.exception.ResourceNotFoundException;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public UsuarioResponse crearUsuario(UsuarioCreateRequest request){
        if(usuarioRepository.existsByEmail(request.email())){
            throw new ConflictException("Ya existe un usuario con ese email");
        }
        Rol rol = rolRepository.findById(request.rolId())
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado"));
        Usuario usuario = new Usuario(
                request.nombreCompleto(),
                request.email(),
                passwordEncoder.encode(request.password()),
                rol
        );
        if(request.managerId() != null){
            Usuario manager = usuarioRepository.findById(request.managerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager no encontrado"));
            usuario.setManager(manager);
        }

        Usuario guardado = usuarioRepository.save(usuario);
        return toResponse(guardado);
    }
    @Transactional
    public UsuarioResponse desactivarUsuario(Long id){
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        usuario.setActivo(false);
        Usuario guardado = usuarioRepository.save(usuario);
        return toResponse(guardado);
    }

    private UsuarioResponse toResponse(Usuario usuario){
        Long managerId = usuario.getManager() != null ? usuario.getManager().getId() : null;
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombreCompleto(),
                usuario.getEmail(),
                usuario.isActivo(),
                usuario.getFechaCreacion(),
                usuario.getRol().getNombre(),
                managerId
        );
    }
}
