package com.taskflow.controller;

import com.taskflow.config.SecurityConfig;
import com.taskflow.dto.DashboardResumenResponse;
import com.taskflow.entity.Rol;
import com.taskflow.entity.Usuario;
import com.taskflow.repository.UsuarioRepository;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.security.JwtService;
import com.taskflow.security.RestAccessDeniedHandler;
import com.taskflow.security.RestAuthenticationEntryPoint;
import com.taskflow.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(controllers = DashboardController.class)
@Import({
    SecurityConfig.class,
    JwtAuthenticationFilter.class,
    RestAuthenticationEntryPoint.class,
    RestAccessDeniedHandler.class
})

class DashboardControllerSecurityTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private DashboardService dashboardService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @Test
    void resumen_sinToken_devuelve401() throws Exception {
        mockMvc.perform(get("/api/dashboard/resumen"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void resumen_conTokenValido_devuelve200() throws Exception {
        Usuario admin = new Usuario("Admin", "admin@taskflow.com", "hash", new Rol("ADMIN", "ADMIN"));

        when(jwtService.isTokenValid("token-valido")).thenReturn(true);
        when(jwtService.extractEmail("token-valido")).thenReturn("admin@taskflow.com");
        when(usuarioRepository.findByEmailWithRole("admin@taskflow.com")).thenReturn(Optional.of(admin));
        when(dashboardService.obtenerResumen()).thenReturn(new DashboardResumenResponse(1,2,3,6,1,2,3,0,1));

        mockMvc.perform(get("/api/dashboard/resumen").header("Authorization", "Bearer token-valido"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(6))
                .andExpect(jsonPath("$.pending").value(1))
                .andExpect(jsonPath("$.overdue").value(0))
                .andExpect(jsonPath("$.dueSoon").value(1));

    }

}
