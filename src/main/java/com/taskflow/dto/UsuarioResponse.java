package com.taskflow.dto;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nombreCompleto,
        String email,
        boolean activo,
        LocalDateTime fechaCreacion,
        String rolNombre,
        Long managerId
) {
}
