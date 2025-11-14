package com.safecryptostocks.backend.repository;

import com.safecryptostocks.backend.model.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionRecord, Long> {
    List<TransactionRecord> findByUserEmailOrderByTimestampDesc(String userEmail);
}
