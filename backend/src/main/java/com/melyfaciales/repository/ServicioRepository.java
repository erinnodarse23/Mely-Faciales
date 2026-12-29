package com.melyfaciales.repository;

import com.melyfaciales.domain.Servicio;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServicioRepository extends JpaRepository<Servicio, UUID> {

    List<Servicio> findByActivoTrueOrderByOrdenAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Servicio s WHERE s.id = :id")
    Optional<Servicio> findByIdBloqueada(@Param("id") UUID id);
}
