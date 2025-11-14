package com.safecryptostocks.backend.service;

import com.safecryptostocks.backend.model.Wallet;
import com.safecryptostocks.backend.model.WalletTransaction;
import com.safecryptostocks.backend.repository.WalletRepository;
import com.safecryptostocks.backend.repository.WalletTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private WalletTransactionRepository walletTransactionRepository;

    // ✅ Get or create wallet
    @Transactional
    public Wallet getOrCreateWallet(String userEmail) {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("User email required");
        }

        Optional<Wallet> existing = walletRepository.findByUserEmailIgnoreCase(userEmail.trim());
        if (existing.isPresent()) {
            return existing.get();
        }

        Wallet newWallet = new Wallet();
        newWallet.setUserEmail(userEmail.trim().toLowerCase());
        newWallet.setBalance(BigDecimal.ZERO);
        newWallet.setTotalDeposits(BigDecimal.ZERO);
        newWallet.setTotalWithdrawals(BigDecimal.ZERO);
        newWallet.setLastUpdated(LocalDateTime.now());
        return walletRepository.save(newWallet);
    }

    // ✅ Deposit funds
    @Transactional
    public Wallet addFunds(String userEmail, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }

        Wallet wallet = getOrCreateWallet(userEmail);
        wallet.setBalance(wallet.getBalance().add(amount));
        wallet.setTotalDeposits(wallet.getTotalDeposits().add(amount));
        wallet.setLastUpdated(LocalDateTime.now());
        walletRepository.save(wallet);

        // Log transaction
        walletTransactionRepository.save(new WalletTransaction(userEmail, "Deposit", amount));

        return wallet;
    }

    // ✅ Withdraw funds
    @Transactional
    public Wallet withdrawFunds(String userEmail, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }

        Wallet wallet = getOrCreateWallet(userEmail);
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance.");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setTotalWithdrawals(wallet.getTotalWithdrawals().add(amount));
        wallet.setLastUpdated(LocalDateTime.now());
        walletRepository.save(wallet);

        // Log transaction
        walletTransactionRepository.save(new WalletTransaction(userEmail, "Withdraw", amount));

        return wallet;
    }

    // ✅ Deduct for crypto purchase
    @Transactional
    public void deductForPurchase(String userEmail, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than zero.");

        Wallet wallet = getOrCreateWallet(userEmail);
        if (wallet.getBalance().compareTo(amount) < 0)
            throw new IllegalStateException("Insufficient funds in wallet for this purchase!");

        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setLastUpdated(LocalDateTime.now());
        walletRepository.save(wallet);
    }

    // ✅ Get wallet info
    public Wallet getWallet(String userEmail) {
        return getOrCreateWallet(userEmail);
    }

    // ✅ Get wallet transaction history
    public List<WalletTransaction> getTransactions(String userEmail) {
        return walletTransactionRepository.findByUserEmailOrderByTimestampDesc(userEmail.trim().toLowerCase());
    }
}
