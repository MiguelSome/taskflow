package com.taskflow.repository;

import com.taskflow.entity.EstadoTarea;
import com.taskflow.entity.Prioridad;
import com.taskflow.entity.Tarea;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findByEstado(EstadoTarea estado);
    List<Tarea> findByAsignadoA_Id(Long usuarioId);
    List<Tarea> findByCreador_Id(Long usuarioId);

    @Query("SELECT DISTINCT t FROM Tarea t " +
    "WHERE t.creador.id = :managerId " +
    "OR t.asignadoA.manager.id = :managerId")
    List<Tarea> findVisiblesParaManager(@Param("managerId") Long managerId);

    @Query("SELECT t FROM Tarea t " +
    "WHERE (:estado IS NULL OR t.estado = :estado) "+
    "AND (:prioridad IS NULL OR t.prioridad = :prioridad)" +
    "AND (:q IS NULL OR LOWER(t.titulo) LIKE LOWER (CONCAT('%', :q, '%'))"+
    "OR LOWER(t.descripcion) LIKE LOWER (CONCAT('%', :q, '%')))")
    Page<Tarea> findAllFiltradas(@Param("estado") EstadoTarea estado,
                                 @Param("prioridad") Prioridad prioridad,
                                 @Param("q") String q,
                                 Pageable pageable);

    @Query("SELECT t FROM Tarea t WHERE t.asignadoA.id = :usuarioId " +
            "AND (:estado IS NULL OR t.estado = :estado) " +
            "AND (:prioridad IS NULL OR t.prioridad = :prioridad) " +
            "AND (:q IS NULL OR LOWER(t.titulo) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "OR LOWER(t.descripcion) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Tarea> findByAsignadoAIdFiltradas(@Param("usuarioId")Long usuarioId,
                                           @Param("estado") EstadoTarea estado,
                                           @Param("prioridad")Prioridad prioridad,
                                           @Param("q") String q,
                                           Pageable pageable);

    @Query(
            value = "SELECT DISTINCT t FROM Tarea t " +
                    "LEFT JOIN t.asignadoA a " +
                    "LEFT JOIN a.manager m " +
                    "WHERE (t.creador.id = :managerId OR m.id = :managerId) " +
                    "AND (:estado IS NULL OR t.estado = :estado) " +
                    "AND (:prioridad IS NULL OR t.prioridad = :prioridad) " +
                    "AND (:q IS NULL OR LOWER(t.titulo) LIKE LOWER(CONCAT('%', :q, '%'))" +
                    "OR LOWER(t.descripcion) LIKE LOWER(CONCAT('%', :q, '%')))",
            countQuery = "SELECT COUNT(DISTINCT t.id) FROM Tarea t " +
                    "LEFT JOIN t.asignadoA a " +
                    "LEFT JOIN a.manager m " +
                    "WHERE (t.creador.id = :managerId OR m.id = :managerId) " +
                    "AND (:estado IS NULL OR t.estado = :estado) " +
                    "AND (:prioridad IS NULL OR t.prioridad = :prioridad) " +
                    "AND (:q IS NULL OR LOWER(t.titulo) LIKE LOWER(CONCAT('%', :q, '%')) " +
                    "OR LOWER(t.descripcion) LIKE LOWER(CONCAT('%', :q, '%')))"
    )
    Page<Tarea> findVisiblesParaManagerFiltradas(@Param("managerId") Long managerId,
                                                 @Param("estado") EstadoTarea estado,
                                                 @Param("prioridad")Prioridad prioridad,
                                                 @Param("q") String q,
                                                 Pageable pageable);

    long countByEstado(EstadoTarea estado);

    long countByAsignadoA_IdAndEstado(long usuarioId, EstadoTarea estado);

    @Query("SELECT COUNT(DISTINCT t.id) FROM Tarea t " +
            "LEFT JOIN t.asignadoA a " +
            "LEFT JOIN a.manager m " +
            "WHERE (t.creador.id = :managerId OR m.id = :managerId) " +
            "AND t.estado = :estado")
    long countVisiblesParaManagerByEstado(@Param("managerId") Long managerId,
                                          @Param("estado") EstadoTarea estado);

    long countByPrioridad(Prioridad prioridad);

    long countByAsignadoA_IdAndPrioridad(long usuarioId, Prioridad prioridad);
    @Query("SELECT COUNT(DISTINCT t.id) FROM Tarea t " +
            "LEFT JOIN t.asignadoA a " +
            "LEFT JOIN a.manager m " +
            "WHERE (t.creador.id = :managerId OR m.id = :managerId) " +
            "AND t.prioridad = :prioridad")
    long countVisiblesParaManagerByPrioridad(@Param("managerId") Long manager,
                                             @Param("prioridad") Prioridad prioridad);
    //ADMIN
    long countByEstadoNotAndFechaLimiteBefore(EstadoTarea estado, LocalDateTime ahora);

    long countByEstadoNotAndFechaLimiteBetween(EstadoTarea estado, LocalDateTime inicio, LocalDateTime fin);

    //EMPLOYEE
    long countByAsignadoA_IdAndEstadoNotAndFechaLimiteBefore(Long usuarioId, EstadoTarea estado, LocalDateTime ahora);
    long countByAsignadoA_IdAndEstadoNotAndFechaLimiteBetween(Long usuarioId, EstadoTarea estado, LocalDateTime inicio, LocalDateTime fin);

    //manager
    @Query("SELECT COUNT(DISTINCT t.id) FROM Tarea t " +
            "LEFT JOIN t.asignadoA a " +
            "LEFT JOIN a.manager m " +
            "WHERE (t.creador.id = :managerId OR m.id = :managerId) " +
            "AND t.estado <> :estado " +
            "AND t.fechaLimite < :ahora")
    long countVisiblesParaManagerVencidas(@Param("managerId") Long managerId,
                                          @Param("estado") EstadoTarea estado,
                                          @Param("ahora") LocalDateTime ahora);
    @Query("SELECT COUNT(DISTINCT t.id) FROM Tarea t " +
            "LEFT JOIN t.asignadoA a " +
            "LEFT JOIN a.manager m " +
            "WHERE (t.creador.id = :managerId OR m.id = :managerId) " +
            "AND t.estado <> :estado " +
            "AND t.fechaLimite BETWEEN :ahora AND :fin")

    long countVisiblesParaManagerProximas(@Param("managerId") Long managerId,
                                          @Param("estado") EstadoTarea estado,
                                          @Param("ahora") LocalDateTime ahora,
                                          @Param("fin") LocalDateTime fin);
}

