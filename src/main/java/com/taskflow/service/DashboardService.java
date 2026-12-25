package com.taskflow.service;


import com.taskflow.dto.DashboardResumenResponse;
import com.taskflow.entity.EstadoTarea;
import com.taskflow.entity.Prioridad;
import com.taskflow.entity.Usuario;
import com.taskflow.exception.ForbiddenException;
import com.taskflow.exception.UnauthorizedException;
import com.taskflow.repository.TareaRepository;
import com.taskflow.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DashboardService {
    private final TareaRepository tareaRepository;
    private final UsuarioRepository usuarioRepository;
    private final long diasProximosAVencer;


    public DashboardService(TareaRepository tareaRepository,
                            UsuarioRepository usuarioRepository,
                            @Value("${app.dashboard.due-soon-days:7}") long
            diasProximosAVencer) {
        this.tareaRepository = tareaRepository;
        this.usuarioRepository = usuarioRepository;
        this.diasProximosAVencer = diasProximosAVencer;
    }

    @Transactional(readOnly = true)
    public DashboardResumenResponse obtenerResumen() {
        Usuario usuario = getUsuarioAutenticado();
        String rol = usuario.getRol().getNombre();

        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime finVentana = ahora.plusDays(diasProximosAVencer);

        long pending;
        long inProgress;
        long completed;
        long low;
        long medium;
        long high;
        long overdue;
        long dueSoon;

        switch (rol) {
            case "ADMIN" -> {
                pending = tareaRepository.countByEstado(EstadoTarea.PENDING);
                inProgress = tareaRepository.countByEstado(EstadoTarea.IN_PROGRESS);
                completed = tareaRepository.countByEstado(EstadoTarea.COMPLETED);
                low = tareaRepository.countByPrioridad(Prioridad.LOW);
                medium = tareaRepository.countByPrioridad(Prioridad.MEDIUM);
                high = tareaRepository.countByPrioridad(Prioridad.HIGH);
                overdue = tareaRepository.countByEstadoNotAndFechaLimiteBefore(EstadoTarea.COMPLETED, ahora);
                dueSoon = tareaRepository.countByEstadoNotAndFechaLimiteBetween(EstadoTarea.COMPLETED, ahora, finVentana);
            }
            case "MANAGER" -> {
                pending = tareaRepository.countVisiblesParaManagerByEstado(usuario.getId(), EstadoTarea.PENDING);
                inProgress = tareaRepository.countVisiblesParaManagerByEstado(usuario.getId(), EstadoTarea.IN_PROGRESS);
                completed = tareaRepository.countVisiblesParaManagerByEstado(usuario.getId(), EstadoTarea.COMPLETED);
                low = tareaRepository.countVisiblesParaManagerByPrioridad(usuario.getId(), Prioridad.LOW);
                medium = tareaRepository.countVisiblesParaManagerByPrioridad(usuario.getId(), Prioridad.MEDIUM);
                high = tareaRepository.countVisiblesParaManagerByPrioridad(usuario.getId(), Prioridad.HIGH);
                overdue = tareaRepository.countVisiblesParaManagerVencidas(usuario.getId(), EstadoTarea.COMPLETED, ahora);
                dueSoon = tareaRepository.countVisiblesParaManagerProximas(usuario.getId(), EstadoTarea.COMPLETED, ahora, finVentana);
            }
            case "EMPLOYEE" -> {
                pending = tareaRepository.countByAsignadoA_IdAndEstado(usuario.getId(), EstadoTarea.PENDING);
                inProgress = tareaRepository.countByAsignadoA_IdAndEstado(usuario.getId(), EstadoTarea.IN_PROGRESS);
                completed = tareaRepository.countByAsignadoA_IdAndEstado(usuario.getId(), EstadoTarea.COMPLETED);
                low = tareaRepository.countByAsignadoA_IdAndPrioridad(usuario.getId(), Prioridad.LOW);
                medium = tareaRepository.countByAsignadoA_IdAndPrioridad(usuario.getId(), Prioridad.MEDIUM);
                high = tareaRepository.countByAsignadoA_IdAndPrioridad(usuario.getId(), Prioridad.HIGH);
                overdue = tareaRepository.countByAsignadoA_IdAndEstadoNotAndFechaLimiteBefore(usuario.getId(), EstadoTarea.COMPLETED, ahora);
                dueSoon = tareaRepository.countByAsignadoA_IdAndEstadoNotAndFechaLimiteBetween(usuario.getId(), EstadoTarea.COMPLETED, ahora, finVentana);
            }
            default -> throw new ForbiddenException("Rol no autorizado para ver el dashboard.");
        }
        long total = pending + inProgress + completed;
        return new DashboardResumenResponse(pending, inProgress, completed, total, low, medium, high, overdue, dueSoon);
    }

    private Usuario getUsuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new ForbiddenException("Usuario no autenticado");
        }
        return usuarioRepository.findByEmailWithRole(authentication.getName()).orElseThrow(() -> new UnauthorizedException("Usuario autenticado no encontrado."));
    }
}

