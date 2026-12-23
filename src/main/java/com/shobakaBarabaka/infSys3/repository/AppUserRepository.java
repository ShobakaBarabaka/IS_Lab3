package com.shobakaBarabaka.infSys3.repository;

import com.shobakaBarabaka.infSys3.model.AppUser;
import com.shobakaBarabaka.infSys3.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByRole(Role role);
}