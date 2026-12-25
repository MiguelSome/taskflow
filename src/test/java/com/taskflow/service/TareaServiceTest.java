package com.taskflow.service;

import com.taskflow.dto.TareaCreateRequest;
import com.taskflow.dto.TareaResponse;
import com.taskflow.entity.Prioridad;
import com.taskflow.entity.Rol;
import com.taskflow.entity.Tarea;
import com.taskflow.entity.Usuario;
import com.taskflow.exception.ForbiddenException;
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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
}
