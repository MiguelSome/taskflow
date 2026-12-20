package com.taskflow.service;

import com.taskflow.dto.TareaCreateRequest;
import com.taskflow.dto.TareaResponse;
import com.taskflow.entity.Tarea;
import com.taskflow.entity.Usuario;
import com.taskflow.exception.ConflictException;
import com.taskflow.exception.ForbiddenException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.exception.UnauthorizedException;
import com.taskflow.repository.TareaRepository;
import com.taskflow.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TareaService {
    private final TareaRepository tareaRepository;
    private final UsuarioRepository usuarioRepository;

    public TareaService(TareaRepository tareaRepository, UsuarioRepository usuarioRepository) {
        this.tareaRepository = tareaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public TareaResponse crearTarea(TareaCreateRequest request) {
        Usuario creador = getUsuarioAutenticado();
        validarPuedeCrear(creador);

        Tarea tarea = new Tarea(
                request.titulo(),
                request.descripcion(),
                request.prioridad(),
                creador
        );
        tarea.setFechaLimite(request.fechaLimite());

        if (request.asignadoAId() != null) {
            Usuario asignado = usuarioRepository.findById(request.asignadoAId())
                    .orElseThrow(()-> new ResourceNotFoundException("Usuario asignado no encontrado."));
            validarAsignacion(creador, asignado);
            tarea.setAsignadoA(asignado);
        }

        Tarea guardada = tareaRepository.save(tarea);
        return toResponse(guardada);
    }
    private Usuario getUsuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("No autenticado");
        }
        return usuarioRepository.findByEmailWithRole(authentication.getName())
                .orElseThrow(() -> new UnauthorizedException("Usuario autenticado no encontrado"));
    }

    private void validarPuedeCrear(Usuario creador) {
        String rol = creador.getRol().getNombre();
        if (!"ADMIN".equals(rol) && !"MANAGER".equals(rol)) {
            throw new ForbiddenException("No tiene permiso para realizar la operación");
        }
    }
    private void validarAsignacion(Usuario creador,Usuario asignado){
        if (!asignado.isActivo()) {
            throw new ConflictException("No se puede asignar la tarea a un usuario inactivo");
        }

        String rolCreador = creador.getRol().getNombre();
        if ("MANAGER".equals(rolCreador)) {
            boolean esDeSuEquipo = asignado.getManager() != null
                    && asignado.getManager().getId().equals(creador.getId());
            if (!esDeSuEquipo) {
                throw new ForbiddenException("Un manager solo puede asignar tareas a usuarios de su equipo");
            }
        }
    }
    private TareaResponse toResponse(Tarea tarea) {
        Long asignadoAId = tarea.getAsignadoA() != null ? tarea.getAsignadoA().getId() : null;
        String asignadoANombre = tarea.getAsignadoA() != null ? tarea.getAsignadoA().getNombreCompleto() : null;

        return new TareaResponse(
                tarea.getId(),
                tarea.getTitulo(),
                tarea.getDescripcion(),
                tarea.getFechaCreacion(),
                tarea.getFechaLimite(),
                tarea.getPrioridad(),
                tarea.getEstado(),
                tarea.getCreador().getId(),
                tarea.getCreador().getNombreCompleto(),
                asignadoAId,
                asignadoANombre
        );
    }
    @Transactional(readOnly = true)
    public List<TareaResponse> listarTareas() {
        Usuario usuario = getUsuarioAutenticado();
        String rol = usuario.getRol().getNombre();

        List<Tarea> tareas = switch (rol) {
            case "ADMIN" -> tareaRepository.findAll();
            case "MANAGER" -> tareaRepository.findVisiblesParaManager(usuario.getId());
            case "EMPLOYEE" -> tareaRepository.findByAsignadoA_Id(usuario.getId());
            default -> throw new ForbiddenException("Rol no autorizado para listar tareas");
        };
        return tareas.stream()
                .map(this::toResponse)
                .toList();
    }
}
