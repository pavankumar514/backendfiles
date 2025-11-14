package com.safecryptostocks.backend.service;

import com.safecryptostocks.backend.model.PortfolioEntry;
import com.safecryptostocks.backend.model.TransactionRecord;
import com.safecryptostocks.backend.repository.PortfolioRepository;
import com.safecryptostocks.backend.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PortfolioService {

    @Autowired
    private PortfolioRepository portfolioRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private WalletService walletService;

    /**
     * ✅ BUY coins
     */
    @Transactional
    public void buy(String userEmail, String coinId, String coinName, String coinSymbol,
                    BigDecimal quantity, BigDecimal pricePerUnit) {

        if (quantity.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Quantity must be greater than zero.");

        BigDecimal totalValue = pricePerUnit.multiply(quantity);

        // ✅ Step 1: Check wallet balance before proceeding
        walletService.deductForPurchase(userEmail, totalValue);

        // ✅ Step 2: Record transaction
        TransactionRecord tx = new TransactionRecord();
        tx.setUserEmail(userEmail);
        tx.setCoinId(coinId);
        tx.setCoinName(coinName);
        tx.setCoinSymbol(coinSymbol);
        tx.setTradeType("BUY");
        tx.setQuantity(quantity);
        tx.setPrice(pricePerUnit);
        tx.setTotalValue(totalValue);
        transactionRepository.save(tx);

        // ✅ Step 3: Update or create portfolio
        Optional<PortfolioEntry> existingOpt = portfolioRepository.findByUserEmailAndCoinId(userEmail, coinId);
        if (existingOpt.isPresent()) {
            PortfolioEntry entry = existingOpt.get();

            BigDecimal prevQty = entry.getQuantity() != null ? entry.getQuantity() : BigDecimal.ZERO;
            BigDecimal prevInvested = entry.getTotalInvested() != null ? entry.getTotalInvested() : BigDecimal.ZERO;

            BigDecimal newQty = prevQty.add(quantity);
            BigDecimal newTotalInvested = prevInvested.add(totalValue);
            BigDecimal newAvg = newTotalInvested.divide(newQty, 8, BigDecimal.ROUND_HALF_UP);

            entry.setQuantity(newQty);
            entry.setAvgBuyPrice(newAvg);
            entry.setTotalInvested(newTotalInvested);
            portfolioRepository.save(entry);
        } else {
            PortfolioEntry entry = new PortfolioEntry();
            entry.setUserEmail(userEmail);
            entry.setCoinId(coinId);
            entry.setCoinName(coinName);
            entry.setCoinSymbol(coinSymbol);
            entry.setQuantity(quantity);
            entry.setAvgBuyPrice(pricePerUnit);
            entry.setTotalInvested(totalValue);
            portfolioRepository.save(entry);
        }

        System.out.println("✅ Purchase completed successfully for: " + userEmail);
    }

    /**
     * ✅ SELL coins
     */
    @Transactional
    public void sell(String userEmail, String coinId, String coinName, String coinSymbol,
                     BigDecimal quantity, BigDecimal pricePerUnit) {

        if (quantity.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Quantity must be greater than zero.");

        BigDecimal totalValue = pricePerUnit.multiply(quantity);

        Optional<PortfolioEntry> existingOpt = portfolioRepository.findByUserEmailAndCoinId(userEmail, coinId);
        if (existingOpt.isEmpty()) {
            throw new IllegalStateException("No holdings found to sell for this coin: " + coinName);
        }

        PortfolioEntry entry = existingOpt.get();
        BigDecimal prevQty = entry.getQuantity() != null ? entry.getQuantity() : BigDecimal.ZERO;

        if (prevQty.compareTo(quantity) < 0) {
            throw new IllegalStateException("Insufficient coin quantity to sell.");
        }

        // ✅ Record transaction
        TransactionRecord tx = new TransactionRecord();
        tx.setUserEmail(userEmail);
        tx.setCoinId(coinId);
        tx.setCoinName(coinName);
        tx.setCoinSymbol(coinSymbol);
        tx.setTradeType("SELL");
        tx.setQuantity(quantity);
        tx.setPrice(pricePerUnit);
        tx.setTotalValue(totalValue);
        transactionRepository.save(tx);

        // ✅ Update portfolio
        BigDecimal newQty = prevQty.subtract(quantity);
        if (newQty.compareTo(BigDecimal.ZERO) <= 0) {
            portfolioRepository.delete(entry);
        } else {
            BigDecimal prevInvested = entry.getTotalInvested() != null ? entry.getTotalInvested() : BigDecimal.ZERO;
            BigDecimal proportion = newQty.divide(prevQty, 8, BigDecimal.ROUND_HALF_UP);
            BigDecimal newTotalInvested = prevInvested.multiply(proportion);

            entry.setQuantity(newQty);
            entry.setTotalInvested(newTotalInvested);
            portfolioRepository.save(entry);
        }

        // ✅ Add funds back to wallet
        walletService.addFunds(userEmail, totalValue);

        System.out.println("✅ Sale completed successfully for: " + userEmail);
    }

    public List<PortfolioEntry> getPortfolioForUser(String userEmail) {
        return portfolioRepository.findByUserEmail(userEmail);
    }

    public List<TransactionRecord> getTransactionsForUser(String userEmail) {
        return transactionRepository.findByUserEmailOrderByTimestampDesc(userEmail);
    }
}
