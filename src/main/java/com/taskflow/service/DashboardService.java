package com.taskflow.service;


import com.taskflow.dto.DashboardResumenResponse;
import com.taskflow.entity.EstadoTarea;
import com.taskflow.entity.Prioridad;
import com.taskflow.entity.Usuario;
import com.taskflow.exception.ForbiddenException;
import com.taskflow.exception.UnauthorizedException;
import com.taskflow.repository.TareaRepository;
import com.taskflow.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {
    private final TareaRepository tareaRepository;
    private final UsuarioRepository usuarioRepository;


    public DashboardService(TareaRepository tareaRepository, UsuarioRepository usuarioRepository) {
        this.tareaRepository = tareaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResumenResponse obtenerResumen() {
        Usuario usuario = getUsuarioAutenticado();
        String rol = usuario.getRol().getNombre();

        long pending;
        long inProgress;
        long completed;
        long low;
        long medium;
        long high;

        switch (rol) {
            case "ADMIN" -> {
                pending = tareaRepository.countByEstado(EstadoTarea.PENDING);
                inProgress = tareaRepository.countByEstado(EstadoTarea.IN_PROGRESS);
                completed = tareaRepository.countByEstado(EstadoTarea.COMPLETED);
                low = tareaRepository.countByPrioridad(Prioridad.LOW);
                medium = tareaRepository.countByPrioridad(Prioridad.MEDIUM);
                high = tareaRepository.countByPrioridad(Prioridad.HIGH);
            }
            case "MANAGER" -> {
                pending = tareaRepository.countVisiblesParaManagerByEstado(usuario.getId(), EstadoTarea.PENDING);
                inProgress = tareaRepository.countVisiblesParaManagerByEstado(usuario.getId(), EstadoTarea.IN_PROGRESS);
                completed = tareaRepository.countVisiblesParaManagerByEstado(usuario.getId(), EstadoTarea.COMPLETED);
                low = tareaRepository.countVisiblesParaManagerByPrioridad(usuario.getId(), Prioridad.LOW);
                medium = tareaRepository.countVisiblesParaManagerByPrioridad(usuario.getId(), Prioridad.MEDIUM);
                high = tareaRepository.countVisiblesParaManagerByPrioridad(usuario.getId(), Prioridad.HIGH);
            }
            case "EMPLOYEE" -> {
                pending = tareaRepository.countByAsignadoA_IdAndEstado(usuario.getId(), EstadoTarea.PENDING);
                inProgress = tareaRepository.countByAsignadoA_IdAndEstado(usuario.getId(), EstadoTarea.IN_PROGRESS);
                completed = tareaRepository.countByAsignadoA_IdAndEstado(usuario.getId(), EstadoTarea.COMPLETED);
                low = tareaRepository.countByAsignadoA_IdAndPrioridad(usuario.getId(), Prioridad.LOW);
                medium = tareaRepository.countByAsignadoA_IdAndPrioridad(usuario.getId(), Prioridad.MEDIUM);
                high = tareaRepository.countByAsignadoA_IdAndPrioridad(usuario.getId(), Prioridad.HIGH);
            }
            default -> throw new ForbiddenException("Rol no autorizado para ver el dashboard.");
        }
        long total = pending + inProgress + completed;
        return new DashboardResumenResponse(pending, inProgress, completed, total, low, medium, high);
    }
    private Usuario getUsuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null){
            throw new ForbiddenException("Usuario no autenticado");
        }
        return usuarioRepository.findByEmailWithRole(authentication.getName())
                .orElseThrow(() -> new UnauthorizedException("Usuario autenticado no encontrado."));
    }
}
