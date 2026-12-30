package com.matricverify.repository;

import com.matricverify.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CertificateRepository extends JpaRepository<Certificate, UUID> {
    Optional<Certificate> findBySha256(String sha256);
    Optional<Certificate> findByMatricRecordId(UUID matricRecordId);
}