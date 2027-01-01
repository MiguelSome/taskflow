package com.taskflow.controller;


import com.taskflow.dto.TareaCreateRequest;
import com.taskflow.dto.TareaEstadoUpdateRequest;
import com.taskflow.dto.TareaResponse;
import com.taskflow.dto.TareaUpdateRequest;
import com.taskflow.entity.EstadoTarea;
import com.taskflow.entity.Prioridad;
import com.taskflow.service.TareaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/tareas")
public class TareaController {

    private final TareaService tareaService;

    public TareaController(TareaService tareaService) {
        this.tareaService = tareaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TareaResponse crearTarea(@Valid @RequestBody TareaCreateRequest request)
    {
        return tareaService.crearTarea(request);
    }
    @GetMapping
    public Page<TareaResponse> listarTareas(
            @RequestParam(required = false) EstadoTarea estado,
            @RequestParam(required = false) Prioridad prioridad,
            @RequestParam(required = false) String q,
            Pageable pageable
    ) {
        return tareaService.listarTareas(estado, prioridad, q, pageable);
    }
    @PatchMapping("/{id}/estado")
    public TareaResponse actualizarEstado(@PathVariable Long id,
                                          @Valid @RequestBody
                                          TareaEstadoUpdateRequest request){
        return tareaService.actualizarEstado(id, request);
    }
    @GetMapping("/{id}")
    TareaResponse obtenerTarea(@PathVariable Long id){
        return tareaService.obtenerTarea(id);
    }
    @PutMapping("/{id}")
    public TareaResponse actualizarTarea(@PathVariable Long id,
                                         @Valid @RequestBody TareaUpdateRequest request){
        return tareaService.actualizarTarea(id, request);
    }
}
