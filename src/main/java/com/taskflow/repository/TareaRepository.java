package com.taskflow.repository;

import com.taskflow.entity.EstadoTarea;
import com.taskflow.entity.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findByEstado(EstadoTarea estado);
    List<Tarea> findByAsignadoA_Id(Long usuarioId);
    List<Tarea> findByCreador_Id(Long usuarioId);

    @Query("SELECT DISTINCT t FROM Tarea t " +
    "WHERE t.creador.id = :managerId " +
    "OR t.asignadoA.manager.id = :managerId")
    List<Tarea> findVisiblesParaManager(@Param("managerId") Long managerId);
}
