package com.melyfaciales.repository;

import com.melyfaciales.domain.ResultadoCaso;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultadoCasoRepository extends JpaRepository<ResultadoCaso, UUID> {

    List<ResultadoCaso> findByActivoTrueOrderByOrdenAsc();
}
