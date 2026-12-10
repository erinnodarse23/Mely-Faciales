package com.melyfaciales.repository;

import com.melyfaciales.domain.Servicio;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicioRepository extends JpaRepository<Servicio, UUID> {

    @EntityGraph(attributePaths = "microservicios")
    List<Servicio> findByActivoTrue();
}
