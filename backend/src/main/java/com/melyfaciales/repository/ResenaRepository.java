package com.melyfaciales.repository;

import com.melyfaciales.domain.EstadoResena;
import com.melyfaciales.domain.Resena;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResenaRepository extends JpaRepository<Resena, UUID> {

    List<Resena> findByEstadoOrderByIdDesc(EstadoResena estado);
}
