package com.melyfaciales.repository;

import com.melyfaciales.domain.ServicioOpcion;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicioOpcionRepository extends JpaRepository<ServicioOpcion, UUID> {
}
