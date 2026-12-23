package com.shobakaBarabaka.infSys3.repository;

import com.shobakaBarabaka.infSys3.model.Ring;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RingRepository extends JpaRepository<Ring, Long> {
    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    Optional<Ring> findFirstByName(String name);
}
