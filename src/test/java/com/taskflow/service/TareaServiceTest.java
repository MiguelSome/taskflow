package com.taskflow.service;

import com.taskflow.dto.TareaCreateRequest;
import com.taskflow.dto.TareaEstadoUpdateRequest;
import com.taskflow.dto.TareaResponse;
import com.taskflow.dto.TareaUpdateRequest;
import com.taskflow.entity.*;
import com.taskflow.exception.ForbiddenException;
import com.taskflow.repository.TareaRepository;
import com.taskflow.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TareaServiceTest {
    @Mock
    private TareaRepository tareaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    private TareaService tareaService;

    @BeforeEach
    void setUp() {
        tareaService = new TareaService(tareaRepository, usuarioRepository);
    }
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }
    @Test
    void crearTarea_employee_lanzaForbidden() {
        Usuario employee = usuarioConRol(3L, "Empleado", "empleado@taskflow.com", "EMPLOYEE", null);
        autenticar(employee.getEmail());
        when(usuarioRepository.findByEmailWithRole(employee.getEmail())).thenReturn(Optional.of(employee));

        TareaCreateRequest request = new TareaCreateRequest(
                "Tarea", "Desc", Prioridad.MEDIUM,null,null
        );
        assertThrows(ForbiddenException.class, () -> tareaService.crearTarea(request));
        verify(tareaRepository, never()).save(any());
    }
    @Test
    void crearTarea_managerAsignaFueraDeEquipo_lanzaForbidden() {
        Usuario manager = usuarioConRol(2L, "Manager","manager@taskflow.com", "MANAGER", null);
        Usuario otroEquipo = usuarioConRol(4L, "Empleado 2", "emp2@taskflow.com",  "EMPLOYEE", null);
        //Manager distinto null
        autenticar(manager.getEmail());
        when(usuarioRepository.findByEmailWithRole(manager.getEmail())).thenReturn(Optional.of(manager));

        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(otroEquipo));

        TareaCreateRequest request = new TareaCreateRequest(
                "Tarea", "Desc", Prioridad.HIGH,null,4L
        );
        assertThrows(ForbiddenException.class, () -> tareaService.crearTarea(request));
        verify(tareaRepository, never()).save(any());
    }
    @Test
    void crearTarea_managerAsignaASuEquipo_guardaYDevuelve() {
        Usuario manager = usuarioConRol(2L, "Manager", "manager@taskflow.com", "MANAGER", null);
        Usuario deSuEquipo = usuarioConRol(3L, "Empleado 1","emp1@taskflow.com", "EMPLOYEE", manager);

        autenticar(manager.getEmail());
        when(usuarioRepository.findByEmailWithRole(manager.getEmail())).thenReturn(Optional.of(manager));

        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(deSuEquipo));
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TareaCreateRequest request = new TareaCreateRequest(
                "Tarea equipo", "Desc", Prioridad.HIGH,null,3L
        );
        TareaResponse response = tareaService.crearTarea(request);

        assertEquals("Tarea equipo", response.titulo());
        assertEquals(2L, response.creadorId());
        assertEquals(3L, response.asignadoAId());
        verify(tareaRepository).save(any(Tarea.class));
    }
    @Test
    void actualizarEstado_employeeTareaAsignada_actualizaEstado() {
        Usuario employee = usuarioConRol(3L, "Empleado", "emp@taskflow.com", "EMPLOYEE", null);
        Usuario creador = usuarioConRol(3L, "Manager", "manager@taskflow.com", "MANAGER", null);
        Tarea tarea = tareaConId(10L, "Tarea", "Desc", Prioridad.HIGH, creador);
        tarea.setAsignadoA(employee);

        autenticar(employee.getEmail());
        when(usuarioRepository.findByEmailWithRole(employee.getEmail())).thenReturn(Optional.of(employee));
        when(tareaRepository.findById(10L)).thenReturn(Optional.of(tarea));
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TareaResponse response = tareaService.actualizarEstado(10L, new TareaEstadoUpdateRequest(EstadoTarea.IN_PROGRESS));

        assertEquals(EstadoTarea.IN_PROGRESS, response.estado());
        verify(tareaRepository).save(any(Tarea.class));
    }

    @Test
    void actualizarEstado_employeeTareaNoAsignada_LanzarForbidden() {
        Usuario employee = usuarioConRol(3L, "Empleado", "emp@taskflow.com", "EMPLOYEE", null);
        Usuario otro = usuarioConRol(4L, "Otro", "otro@taskflow.com", "EMPLOYEE", null);
        Usuario creador = usuarioConRol(2L, "Manager", "manager@taskflow.com", "MANAGER", null);
        Tarea tarea = tareaConId(10L, "Tarea", "Desc", Prioridad.HIGH, creador);
        tarea.setAsignadoA(otro);

        autenticar(employee.getEmail());
        when(usuarioRepository.findByEmailWithRole(employee.getEmail())).thenReturn(Optional.of(employee));
        when(tareaRepository.findById(10L)).thenReturn(Optional.of(tarea));
        assertThrows(ForbiddenException.class,
                () -> tareaService.actualizarEstado(10L, new TareaEstadoUpdateRequest(EstadoTarea.IN_PROGRESS)));
        verify(tareaRepository, never()).save(any());
    }

    @Test
    void actualizarEstado_ManagerNoCreador_LanzarForbidden() {
        Usuario manager = usuarioConRol(2L, "Manager", "manager@taskflow.com", "MANAGER", null);
        Usuario otroCreador = usuarioConRol(99L, "Admin", "admin@taskflow.com", "ADMIN", null);
        Tarea tarea = tareaConId(10L, "Tarea", "Desc", Prioridad.HIGH, otroCreador);

        autenticar(manager.getEmail());
        when(usuarioRepository.findByEmailWithRole(manager.getEmail())).thenReturn(Optional.of(manager));
        when(tareaRepository.findById(10L)).thenReturn(Optional.of(tarea));

        assertThrows(ForbiddenException.class,
                () -> tareaService.actualizarEstado(10L, new TareaEstadoUpdateRequest(EstadoTarea.COMPLETED)));
        verify(tareaRepository, never()).save(any());
    }

    @Test
    void actualizarTarea_managerCreador_editarYReasignarEnSuEquipo() {
        Usuario manager = usuarioConRol(2L, "Manager", "manager@taskflow.com", "MANAGER", null);
        Usuario deSuEquipo = usuarioConRol(3L, "Empleado", "emp@taskflow.com", "EMPLOYEE", manager);
        Tarea tarea = tareaConId(10L, "Original", "Desc Original", Prioridad.LOW, manager);

        autenticar(manager.getEmail());
        when(usuarioRepository.findByEmailWithRole(manager.getEmail())).thenReturn(Optional.of(manager));
        when(tareaRepository.findById(10L)).thenReturn(Optional.of(tarea));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(deSuEquipo));
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TareaUpdateRequest request = new TareaUpdateRequest(
                "Editada", "Nueva desc", Prioridad.HIGH,null, 3L);

        TareaResponse response = tareaService.actualizarTarea(10L, request);

        assertAll(
                () -> assertEquals("Editada", response.titulo()),
                () -> assertEquals("Nueva desc", response.descripcion()),
                () -> assertEquals(Prioridad.HIGH,  response.prioridad()),
                () -> assertEquals(3L, response.asignadoAId())
        );
        verify(tareaRepository).save(any(Tarea.class));
    }

    @Test
    void actualizarTarea_managerNoCreador_lanzaForbidden() {
        Usuario manager = usuarioConRol(2L, "Manager", "manager@taskflow.com", "MANAGER", null);
        Usuario otroCreador = usuarioConRol(99L, "Admin", "admin@taskflow.com", "ADMIN", null);
        Tarea tarea = tareaConId(10L, "Original", "Desc", Prioridad.LOW, otroCreador);

        autenticar(manager.getEmail());
        when(usuarioRepository.findByEmailWithRole(manager.getEmail())).thenReturn(Optional.of(manager));
        when(tareaRepository.findById(10L)).thenReturn(Optional.of(tarea));

        TareaUpdateRequest request = new TareaUpdateRequest(
                "Editada", "Nueva desc", Prioridad.HIGH,null, null
        );

        assertThrows(ForbiddenException.class, () -> tareaService.actualizarTarea(10L, request));
        verify(tareaRepository, never()).save(any());
    }

    @Test
    void actualizarTarea_employeePropietarioAsignado_lanzaForbidden() {
        Usuario employee = usuarioConRol(3L, "Empleado", "emp@taskflow.com", "EMPLOYEE", null);;
        Usuario creador = usuarioConRol(2L, "Manager", "manager@taskflow.com", "MANAGER", null);
        Tarea tarea = tareaConId(10L, "Original", "Desc", Prioridad.LOW, creador);
        tarea.setAsignadoA(employee); // ¡es su tarea asignada, aun así No puede editarla!
        autenticar(employee.getEmail());
        when(usuarioRepository.findByEmailWithRole(employee.getEmail())).thenReturn(Optional.of(employee));
        when(tareaRepository.findById(10L)).thenReturn(Optional.of(tarea));

        TareaUpdateRequest request = new TareaUpdateRequest(
                "Intento editar", "No permitido",  Prioridad.LOW,null, 3L);

        assertThrows(ForbiddenException.class, () -> tareaService.actualizarTarea(10L, request));
        verify(tareaRepository, never()).save(any());
    }

    @Test
    void listarTareas_admin_usaFindAllFiltradas() {
        Usuario admin = usuarioConRol(1L, "Admin", "admin@taskflow.com", "ADMIN", null);
        Tarea tarea = tareaConId(10L, "Tarea admin", "Desc", Prioridad.HIGH, admin);

        autenticar(admin.getEmail());
        when(usuarioRepository.findByEmailWithRole(admin.getEmail())).thenReturn(Optional.of(admin));
        Pageable pageable = PageRequest.of(0, 10);
        when(tareaRepository.findAllFiltradas(null, null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(tarea), pageable, 1));

        Page<TareaResponse> resultado = tareaService.listarTareas(null, null, null, pageable);

        assertEquals(1, resultado.getContent().size());
        assertEquals(10L, resultado.getContent().get(0).id());
        verify(tareaRepository).findAllFiltradas(null, null, null, pageable);
        verify(tareaRepository, never()).findVisiblesParaManagerFiltradas(any(), any(), any(), any(), any());
        verify(tareaRepository, never()).findByAsignadoAIdFiltradas(any(), any(), any(), any(), any());
    }

    @Test
    void listarTareas_manager_usaConsultaDeSuAmbito() {
        Usuario manager = usuarioConRol(2L, "Manager", "manager@taskflow.com", "MANAGER", null);
        Tarea tarea = tareaConId(10L, "Tarea manager", "Desc", Prioridad.MEDIUM, manager);

        autenticar(manager.getEmail());
        when(usuarioRepository.findByEmailWithRole(manager.getEmail())).thenReturn(Optional.of(manager));
        Pageable pageable = PageRequest.of(0, 10);
        when(tareaRepository.findVisiblesParaManagerFiltradas(2L, null, null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(tarea), pageable, 1));

        Page<TareaResponse> resultado = tareaService.listarTareas(null, null, null, pageable);

        assertEquals(1, resultado.getTotalElements());
        verify(tareaRepository).findVisiblesParaManagerFiltradas(2L, null, null, null, pageable);
        verify(tareaRepository, never()).findAllFiltradas(any(), any(), any(), any());
    }

    @Test
    void listarTareas_employee_usaConsultaPorAsignado() {
        Usuario employee = usuarioConRol(3L, "Empleado", "emp@taskflow.com", "EMPLOYEE", null);
        Usuario creador = usuarioConRol(2L, "Manager", "manager@taskflow.com", "MANAGER", null);
        Tarea tarea = tareaConId(10L, "Tarea employee", "Desc", Prioridad.LOW, creador);
        tarea.setAsignadoA(employee);

        autenticar(employee.getEmail());
        when(usuarioRepository.findByEmailWithRole(employee.getEmail())).thenReturn(Optional.of(employee));
        Pageable pageable = PageRequest.of(0, 10);
        when(tareaRepository.findByAsignadoAIdFiltradas(3L, null, null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(tarea), pageable, 1));
        Page<TareaResponse> resultado = tareaService.listarTareas(null, null, null, pageable);

        assertEquals(1, resultado.getContent().size());
        assertEquals(3L, resultado.getContent().get(0).asignadoAId());
        verify(tareaRepository).findByAsignadoAIdFiltradas(3L, null, null, null, pageable);
        verify(tareaRepository, never()).findAllFiltradas(any(), any(),any(), any());
    }

    @Test
    void listarTareas_admin_normalizaQYLoPasaAlRepositorio() {
        Usuario admin = usuarioConRol(1L, "Admin", "admin@taskflow.com", "ADMIN", null);
        Tarea tarea = tareaConId(10L, "Informe mensual", "Desc", Prioridad.HIGH, admin);

        autenticar(admin.getEmail());
        when(usuarioRepository.findByEmailWithRole(admin.getEmail())).thenReturn(Optional.of(admin));
        Pageable pageable = PageRequest.of(0, 10);
        when(tareaRepository.findAllFiltradas(null, null, "informe", pageable))
                .thenReturn(new PageImpl<>(List.of(tarea), pageable, 1));

        Page<TareaResponse> resultado = tareaService.listarTareas(null, null, "  informe  ", pageable);

        assertEquals(1, resultado.getContent().size());
        verify(tareaRepository).findAllFiltradas(null, null, "informe", pageable);
    }


    private void autenticar(String email) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, null)
        );
    }

    private Usuario usuarioConRol(Long id, String nombre, String email, String rolNombre, Usuario manager){
        Usuario usuario = new Usuario(nombre, email, "hash", new Rol(rolNombre, rolNombre));
        usuario.setManager(manager);
        //id se asigna por reflexión para no tocar la entidad de producción
        try {
            var field = Usuario.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(usuario, id);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        } return usuario;
    }
    private Tarea tareaConId(Long id, String titulo, String descripcion, Prioridad prioridad, Usuario creador) {
        Tarea tarea = new Tarea(titulo, descripcion, prioridad, creador);
        try {
            var field = Tarea.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(tarea, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return tarea;
    }
}
