package com.melyfaciales.repository;

import com.melyfaciales.domain.Administradora;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdministradoraRepository extends JpaRepository<Administradora, UUID> {

    Optional<Administradora> findByUsuario(String usuario);
}
