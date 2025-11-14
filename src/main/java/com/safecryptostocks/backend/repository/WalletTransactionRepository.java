package com.safecryptostocks.backend.repository;

import com.safecryptostocks.backend.model.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {
    List<WalletTransaction> findByUserEmailOrderByTimestampDesc(String userEmail);
}
