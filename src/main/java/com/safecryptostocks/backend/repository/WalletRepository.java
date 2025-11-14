package com.safecryptostocks.backend.repository;

import com.safecryptostocks.backend.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    // Use a case-insensitive lookup to avoid duplicates caused by case differences
    Optional<Wallet> findByUserEmailIgnoreCase(String userEmail); // <<< ADDED
}
