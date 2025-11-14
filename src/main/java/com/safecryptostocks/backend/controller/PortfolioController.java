package com.safecryptostocks.backend.controller;

import com.safecryptostocks.backend.model.PortfolioEntry;
import com.safecryptostocks.backend.model.TransactionRecord;
import com.safecryptostocks.backend.security.TokenUtil;
import com.safecryptostocks.backend.service.EmailContentBuilder;
import com.safecryptostocks.backend.service.MailService;
import com.safecryptostocks.backend.service.PortfolioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portfolio")
@CrossOrigin(origins = "http://localhost:3000")
public class PortfolioController {

    @Autowired
    private PortfolioService portfolioService;

    @Autowired
    private TokenUtil tokenUtil;

    @Autowired
    private MailService mailService;

    @Autowired
    private EmailContentBuilder emailContentBuilder;

    /** ✅ BUY endpoint */
    @PostMapping("/buy")
    public ResponseEntity<?> buy(@RequestHeader("Authorization") String authorization,
                                 @RequestBody Map<String, Object> payload) {
        try {
            String token = authorization.replace("Bearer ", "").trim();
            if (!tokenUtil.validateToken(token))
                return ResponseEntity.status(401).body("Invalid token.");

            String email = tokenUtil.extractEmail(token).trim().toLowerCase();

            String coinId = (String) payload.get("coinId");
            String coinName = (String) payload.get("coinName");
            String coinSymbol = (String) payload.get("coinSymbol");
            BigDecimal quantity = new BigDecimal(String.valueOf(payload.get("quantity")));
            BigDecimal price = new BigDecimal(String.valueOf(payload.get("price")));

            portfolioService.buy(email, coinId, coinName, coinSymbol, quantity, price);

            double total = quantity.doubleValue() * price.doubleValue();
            String subject = "Trade Confirmation — BUY — " + coinSymbol;
            String body = emailContentBuilder.buildTradeEmail(email, "BUY", coinName, coinSymbol,
                    quantity.doubleValue(), price.doubleValue(), total);
            mailService.sendTradeMail(email, subject, body);

            return ResponseEntity.ok("Buy successful and email sent.");

        } catch (IllegalStateException e) {
            // ⚠️ Wallet insufficient funds
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error processing BUY: " + e.getMessage());
        }
    }

    /** ✅ SELL endpoint */
    @PostMapping("/sell")
    public ResponseEntity<?> sell(@RequestHeader("Authorization") String authorization,
                                  @RequestBody Map<String, Object> payload) {
        try {
            String token = authorization.replace("Bearer ", "").trim();
            if (!tokenUtil.validateToken(token))
                return ResponseEntity.status(401).body("Invalid token.");

            String email = tokenUtil.extractEmail(token).trim().toLowerCase();

            String coinId = (String) payload.get("coinId");
            String coinName = (String) payload.get("coinName");
            String coinSymbol = (String) payload.get("coinSymbol");
            BigDecimal quantity = new BigDecimal(String.valueOf(payload.get("quantity")));
            BigDecimal price = new BigDecimal(String.valueOf(payload.get("price")));

            portfolioService.sell(email, coinId, coinName, coinSymbol, quantity, price);

            double total = quantity.doubleValue() * price.doubleValue();
            String subject = "Trade Confirmation — SELL — " + coinSymbol;
            String body = emailContentBuilder.buildTradeEmail(email, "SELL", coinName, coinSymbol,
                    quantity.doubleValue(), price.doubleValue(), total);
            mailService.sendTradeMail(email, subject, body);

            return ResponseEntity.ok("Sell successful and email sent.");

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error processing SELL: " + e.getMessage());
        }
    }

    /** ✅ Get Portfolio */
    @GetMapping
    public ResponseEntity<?> getPortfolio(@RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "").trim();
            if (!tokenUtil.validateToken(token))
                return ResponseEntity.status(401).body("Invalid token.");

            String email = tokenUtil.extractEmail(token).trim().toLowerCase();
            List<PortfolioEntry> list = portfolioService.getPortfolioForUser(email);
            return ResponseEntity.ok(list);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching portfolio: " + e.getMessage());
        }
    }

    /** ✅ Get Transactions */
    @GetMapping("/transactions")
    public ResponseEntity<?> getTransactions(@RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "").trim();
            if (!tokenUtil.validateToken(token))
                return ResponseEntity.status(401).body("Invalid token.");

            String email = tokenUtil.extractEmail(token).trim().toLowerCase();
            List<TransactionRecord> txs = portfolioService.getTransactionsForUser(email);
            return ResponseEntity.ok(txs);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching transactions: " + e.getMessage());
        }
    }
}
