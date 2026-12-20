package com.taskflow.dto;

import com.taskflow.entity.EstadoTarea;
import com.taskflow.entity.Prioridad;

import java.time.LocalDateTime;

public record TareaResponse(
        Long id,
        String titulo,
        String descripcion,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaLimite,
        Prioridad prioridad,
        EstadoTarea estado,
        Long creadorId,
        String creadorNombre,
        Long asignadoAId,
        String asignadoANombre
) {
}
