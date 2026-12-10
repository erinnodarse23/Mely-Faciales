package com.melyfaciales.repository;

import com.melyfaciales.domain.MicroServicio;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MicroServicioRepository extends JpaRepository<MicroServicio, UUID> {

    List<MicroServicio> findByActivoTrueOrderByOrdenAsc();
}
