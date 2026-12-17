package com.taskflow.repository;

import com.taskflow.entity.EstadoTarea;
import com.taskflow.entity.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findByEstado(EstadoTarea estado);
    List<Tarea> findByAsignadoA_Id(Long usuarioId);
    List<Tarea> findByCreador_Id(Long usuarioId);
}
