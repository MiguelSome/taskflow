package com.taskflow.dto;

import com.taskflow.entity.EstadoTarea;
import jakarta.validation.constraints.NotNull;

public record TareaEstadoUpdateRequest(
        @NotNull(message = "El estado es obligatorio")
        EstadoTarea estado
) {
}
