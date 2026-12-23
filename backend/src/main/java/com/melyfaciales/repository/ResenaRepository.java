package com.melyfaciales.repository;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
