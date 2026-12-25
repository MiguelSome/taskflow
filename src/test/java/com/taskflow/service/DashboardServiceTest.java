package com.taskflow.service;


import com.taskflow.dto.DashboardResumenResponse;
import com.taskflow.entity.EstadoTarea;
import com.taskflow.entity.Prioridad;
import com.taskflow.entity.Rol;
import com.taskflow.entity.Usuario;
import com.taskflow.repository.TareaRepository;
import com.taskflow.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private TareaRepository tareaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        dashboardService = new DashboardService(tareaRepository, usuarioRepository, 7);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin@taskflow.com", null)
        );
    }
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }
    @Test
    void obtenerResumen_adminDevuelveConteosTotales() {
        Usuario admin = new Usuario(
                "Admin Demo", "admin@taskflow.com", "hash",
                new Rol("ADMIN", "Administrador")
        );
        when(usuarioRepository.findByEmailWithRole("admin@taskflow.com")).thenReturn(Optional.of(admin));
        when(tareaRepository.countByEstado(EstadoTarea.PENDING)).thenReturn(2L);
        when(tareaRepository.countByEstado(EstadoTarea.IN_PROGRESS)).thenReturn(3L);
        when(tareaRepository.countByEstado(EstadoTarea.COMPLETED)).thenReturn(1L);

        when(tareaRepository.countByPrioridad(Prioridad.LOW)).thenReturn(1L);
        when(tareaRepository.countByPrioridad(Prioridad.MEDIUM)).thenReturn(3L);
        when(tareaRepository.countByPrioridad(Prioridad.HIGH)).thenReturn(2L);

        when(tareaRepository.countByEstadoNotAndFechaLimiteBefore(eq(EstadoTarea.COMPLETED),
                any(LocalDateTime.class))).thenReturn(2L);
        when(tareaRepository.countByEstadoNotAndFechaLimiteBetween(eq(EstadoTarea.COMPLETED),
                any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(1L);

        DashboardResumenResponse resumen = dashboardService.obtenerResumen();

        assertAll(
                () -> assertEquals(2, resumen.pending()),
                () -> assertEquals(3, resumen.inProgress()),
                () -> assertEquals(1, resumen.completed()),
                () -> assertEquals(6, resumen.total()),
                () -> assertEquals(1, resumen.low()),
                () -> assertEquals(3, resumen.medium()),
                () -> assertEquals(2, resumen.high()),
                () -> assertEquals(2,resumen.overdue()),
                () -> assertEquals(1, resumen.dueSoon())
        );
    }
}
