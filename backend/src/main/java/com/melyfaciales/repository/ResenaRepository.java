package com.melyfaciales.repository;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResenaRepository extends JpaRepository<Resena, UUID> {

    @EntityGraph(attributePaths = {
            "servicio",
            "servicios", "servicios.servicio",
            "opciones", "opciones.opcion"
    })
    List<Resena> findByEstadoOrderByFechaDescIdDesc(EstadoResena estado);

    boolean existsByEstadoAndHuellaPersona(EstadoResena estado, String huellaPersona);

    boolean existsByEstadoAndHuellaPersonaAndIdNot(EstadoResena estado, String huellaPersona, UUID id);

    long countByIpEnvioAndFechaAfter(String ipEnvio, Instant fecha);

    @Query("SELECT DISTINCT r FROM Resena r LEFT JOIN r.servicios rs "
            + "WHERE r.servicio.id = :id OR rs.servicio.id = :id")
    List<Resena> findByServicioIdIncluyendoRelaciones(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Resena r WHERE r.id = :id")
    Optional<Resena> findByIdBloqueada(@Param("id") UUID id);
}
