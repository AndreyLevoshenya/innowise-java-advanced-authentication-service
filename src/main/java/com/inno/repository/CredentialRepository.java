package com.inno.repository;

import com.inno.repository.model.Credential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CredentialRepository extends JpaRepository<Credential, Long> {
    Optional<Credential> findByUsername(String username);

    Optional<Credential> findByUserId(UUID userId);

    boolean existsByUsername(String username);

    void deleteByUserId(UUID userId);
}
