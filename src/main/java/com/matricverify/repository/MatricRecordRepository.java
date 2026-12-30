package com.matricverify.repository;

import com.matricverify.entity.MatricRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MatricRecordRepository extends JpaRepository<MatricRecord, UUID> {
    List<MatricRecord> findByUserId(UUID userId);
}
