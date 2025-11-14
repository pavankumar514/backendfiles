package com.safecryptostocks.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class TransactionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_email", nullable = false, length = 150)
    private String userEmail;

    @Column(name = "coin_id", nullable = false, length = 100)
    private String coinId;

    @Column(name = "coin_name", nullable = false, length = 150)
    private String coinName;

    @Column(name = "coin_symbol", length = 50)
    private String coinSymbol;

    @Column(name = "trade_type", length = 10, nullable = false)
    private String tradeType; // BUY or SELL

    @Column(precision = 28, scale = 12)
    private BigDecimal quantity;

    @Column(precision = 28, scale = 8)
    private BigDecimal price; // price per coin at time of trade

    @Column(name = "total_value", precision = 28, scale = 8)
    private BigDecimal totalValue;

    @Column(name = "timestamp")
    private LocalDateTime timestamp = LocalDateTime.now();

    public TransactionRecord() {}

    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getCoinId() { return coinId; }
    public void setCoinId(String coinId) { this.coinId = coinId; }

    public String getCoinName() { return coinName; }
    public void setCoinName(String coinName) { this.coinName = coinName; }

    public String getCoinSymbol() { return coinSymbol; }
    public void setCoinSymbol(String coinSymbol) { this.coinSymbol = coinSymbol; }

    public String getTradeType() { return tradeType; }
    public void setTradeType(String tradeType) { this.tradeType = tradeType; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getTotalValue() { return totalValue; }
    public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
