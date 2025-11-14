package com.safecryptostocks.backend.controller;

import com.safecryptostocks.backend.model.Wallet;
import com.safecryptostocks.backend.model.WalletTransaction;
import com.safecryptostocks.backend.security.TokenUtil;
import com.safecryptostocks.backend.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@CrossOrigin(origins = "http://localhost:3000")
public class WalletController {

    @Autowired
    private WalletService walletService;

    @Autowired
    private TokenUtil tokenUtil;

    /** ✅ Get wallet balance */
    @GetMapping
    public ResponseEntity<?> getWallet(@RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "").trim();
            if (!tokenUtil.validateToken(token))
                return ResponseEntity.status(401).body("Invalid token");

            String email = tokenUtil.extractEmail(token);
            Wallet wallet = walletService.getWallet(email);
            return ResponseEntity.ok(wallet);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error fetching wallet: " + e.getMessage());
        }
    }

    /** ✅ Deposit money */
    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestHeader("Authorization") String authorization,
                                     @RequestBody Map<String, Object> payload) {
        try {
            String token = authorization.replace("Bearer ", "").trim();
            if (!tokenUtil.validateToken(token))
                return ResponseEntity.status(401).body("Invalid token");

            String email = tokenUtil.extractEmail(token);
            BigDecimal amount = new BigDecimal(String.valueOf(payload.get("amount")));

            Wallet wallet = walletService.addFunds(email, amount);
            return ResponseEntity.ok(wallet);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Deposit failed: " + e.getMessage());
        }
    }

    /** ✅ Withdraw money */
    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestHeader("Authorization") String authorization,
                                      @RequestBody Map<String, Object> payload) {
        try {
            String token = authorization.replace("Bearer ", "").trim();
            if (!tokenUtil.validateToken(token))
                return ResponseEntity.status(401).body("Invalid token");

            String email = tokenUtil.extractEmail(token);
            BigDecimal amount = new BigDecimal(String.valueOf(payload.get("amount")));

            Wallet wallet = walletService.withdrawFunds(email, amount);
            return ResponseEntity.ok(wallet);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Withdrawal failed: " + e.getMessage());
        }
    }

    /** ✅ Get wallet transaction history */
    @GetMapping("/transactions")
    public ResponseEntity<?> getTransactions(@RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "").trim();
            if (!tokenUtil.validateToken(token))
                return ResponseEntity.status(401).body("Invalid token");

            String email = tokenUtil.extractEmail(token);
            List<WalletTransaction> txns = walletService.getTransactions(email);
            return ResponseEntity.ok(txns);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error fetching wallet transactions: " + e.getMessage());
        }
    }
}
