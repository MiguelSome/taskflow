package com.taskflow.service;

import com.taskflow.dto.TareaCreateRequest;
import com.taskflow.dto.TareaEstadoUpdateRequest;
import com.taskflow.dto.TareaResponse;
import com.taskflow.dto.TareaUpdateRequest;
import com.taskflow.entity.EstadoTarea;
import com.taskflow.entity.Prioridad;
import com.taskflow.entity.Tarea;
import com.taskflow.entity.Usuario;
import com.taskflow.exception.ConflictException;
import com.taskflow.exception.ForbiddenException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.exception.UnauthorizedException;
import com.taskflow.repository.TareaRepository;
import com.taskflow.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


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
    public Page<TareaResponse> listarTareas(EstadoTarea estado, Prioridad prioridad, String q, Pageable pageable) {
        Usuario usuario = getUsuarioAutenticado();
        String rol = usuario.getRol().getNombre();
        String textoBusqueda = (q == null || q.isBlank()) ? null : q.trim();

        Page<Tarea> tareas = switch (rol){
            case "ADMIN" -> tareaRepository.findAllFiltradas(estado, prioridad, textoBusqueda,pageable);
            case "MANAGER" -> tareaRepository.findVisiblesParaManagerFiltradas(usuario.getId(), estado, prioridad, textoBusqueda,pageable);
            case "EMPLOYEE" -> tareaRepository.findByAsignadoAIdFiltradas(usuario.getId(),  estado, prioridad,textoBusqueda, pageable);
            default -> throw new ForbiddenException("Rol no autorizado para listar tareas");
        };
        return tareas.map(this::toResponse);
    }
    @Transactional
    public TareaResponse actualizarEstado(Long tareaId, TareaEstadoUpdateRequest request) {
        Usuario usuario = getUsuarioAutenticado();
        Tarea tarea = tareaRepository.findById(tareaId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada."));

        validarPuedeCambiarEstado(usuario, tarea);
        tarea.setEstado(request.estado());

        Tarea guardada = tareaRepository.save(tarea);
        return toResponse(guardada);
    }
    private void validarPuedeCambiarEstado(Usuario usuario, Tarea tarea) {
        String rol = usuario.getRol().getNombre();
        if ("ADMIN".equals(rol)) {
            return;
        }
        if ("MANAGER".equals(rol)) {
            if (!tarea.getCreador().getId().equals(usuario.getId())) {
                throw new ForbiddenException("Un manager solo puede editar tareas que creo");
            }
            return;
        }
        if ("EMPLOYEE".equals(rol)) {
            if (tarea.getAsignadoA() == null || !tarea.getAsignadoA().getId().equals(usuario.getId())) {
                throw new ForbiddenException("Solo puedes cambiar el estado de tus tareas asignadas");
            }
            return;
        }
        throw new ForbiddenException("Rol no autorizado para cambiar estado");
    }
    @Transactional(readOnly = true)
    public TareaResponse obtenerTarea(Long tareaId) {
        Usuario usuario = getUsuarioAutenticado();
        Tarea tarea = tareaRepository.findById(tareaId)
                        .orElseThrow(()-> new ResourceNotFoundException("Tarea no encontrada"));
        validarPuedeVerTarea(usuario, tarea);
        return toResponse(tarea);
    }
    private void validarPuedeVerTarea(Usuario usuario, Tarea tarea) {
        String rol = usuario.getRol().getNombre();
        if ("ADMIN".equals(rol)) {
            return;
        }
        if ("MANAGER".equals(rol)) {
            boolean creadaPorManager = tarea.getCreador().getId().equals(usuario.getId());
            boolean asignadaASuEquipo = tarea.getAsignadoA() != null
                    && tarea.getAsignadoA().getManager() != null
                    && tarea.getAsignadoA().getManager().getId().equals(usuario.getId());
            if (creadaPorManager || asignadaASuEquipo) {
                return;
            }
            throw new ForbiddenException("No tiene permiso para ver esta tarea.");
        }
        if ("EMPLOYEE".equals(rol)) {
            boolean asignadoAEmpleado = tarea.getAsignadoA() != null
                    && tarea.getAsignadoA().getId().equals(usuario.getId());
            if (asignadoAEmpleado) {
                return;
            }
            throw new ForbiddenException("No tiene permiso para ver esta tarea.");
        }
        throw new ForbiddenException("Rol no autorizado.");
    }
    @Transactional
    public TareaResponse actualizarTarea(Long tareaId, TareaUpdateRequest request) {
        Usuario usuario = getUsuarioAutenticado();
        Tarea tarea = tareaRepository.findById(tareaId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada"));
        validarPuedeEditarTarea(usuario, tarea);

        tarea.setTitulo(request.titulo());
        tarea.setDescripcion(request.descripcion());
        tarea.setPrioridad(request.prioridad());
        tarea.setFechaLimite(request.fechaLimite());

        if (request.asignadoAId() == null) {
            tarea.setAsignadoA(null);
        } else {
            Usuario asignado = usuarioRepository.findById(request.asignadoAId())
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario asignado no encontrado."));
            validarAsignacion(usuario, asignado);
            tarea.setAsignadoA(asignado);
        }
        Tarea guardada = tareaRepository.save(tarea);
        return toResponse(guardada);
    }
    private void validarPuedeEditarTarea(Usuario usuario, Tarea tarea) {
        String rol = usuario.getRol().getNombre();
        if ("ADMIN".equals(rol)) {
            return;
        }
        if ("MANAGER".equals(rol)) {
            if(!tarea.getCreador().getId().equals(usuario.getId())) {
                throw new ForbiddenException("Un manager solo puede editar tareas que creó.");
            }
            return;
        }
        throw new ForbiddenException("No tiene permisos para editar esta tarea.");
    }
}
