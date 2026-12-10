package com.melyfaciales.repository;

import com.melyfaciales.domain.SobreMi;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SobreMiRepository extends JpaRepository<SobreMi, UUID> {

    Optional<SobreMi> findFirstByOrderByIdAsc();
}
