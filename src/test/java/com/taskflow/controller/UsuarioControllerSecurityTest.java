package com.taskflow.controller;


import com.taskflow.config.SecurityConfig;
import com.taskflow.entity.Rol;
import com.taskflow.entity.Usuario;
import com.taskflow.repository.UsuarioRepository;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.security.JwtService;
import com.taskflow.security.RestAccessDeniedHandler;
import com.taskflow.security.RestAuthenticationEntryPoint;
import com.taskflow.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UsuarioController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class
})
public class UsuarioControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void listarUsuarios_conRolEmployee_devuelve403() throws Exception {
        Usuario employee = new Usuario("Empleado", "empleado@taskflow.com", "hash", new Rol("EMPLOYEE", "Empleado"));

        when(jwtService.isTokenValid("token-employee")).thenReturn(true);
        when(jwtService.extractEmail("token-employee")).thenReturn("empleado@taskflow.com");
        when(usuarioRepository.findByEmailWithRole("empleado@taskflow.com")).thenReturn(Optional.of(employee));

        mockMvc.perform(get("/api/usuarios")
                .header("Authorization", "Bearer token-employee"))
                .andExpect(status().isForbidden());
    }

    @Test
    void listarUsuarios_conRolAdmin_devuelve200() throws Exception {
        Usuario admin = new Usuario("Admin", "admin@taskflow.com", "hash", new Rol("ADMIN", "Admin"));

        when(jwtService.isTokenValid("token-admin")).thenReturn(true);
        when(jwtService.extractEmail("token-admin")).thenReturn("admin@taskflow.com");
        when(usuarioRepository.findByEmailWithRole("admin@taskflow.com")).thenReturn(Optional.of(admin));
        when(usuarioService.listarUsuarios()).thenReturn(List.of());

        mockMvc.perform(get("/api/usuarios")
                .header("Authorization", "Bearer token-admin"))
                .andExpect(status().isOk());
    }
}
