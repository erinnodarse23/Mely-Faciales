package com.melyfaciales.repository;

import com.melyfaciales.domain.Publicacion;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PublicacionRepository extends JpaRepository<Publicacion, UUID> {

    List<Publicacion> findByServicioIdOrderByIdAsc(UUID servicioId);
}
