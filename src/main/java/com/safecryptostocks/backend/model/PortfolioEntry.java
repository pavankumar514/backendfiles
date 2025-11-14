package com.safecryptostocks.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "portfolio")
public class PortfolioEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // We link by user email (simple approach for now)
    @Column(name = "user_email", nullable = false, length = 150)
    private String userEmail;

    @Column(name = "coin_id", nullable = false, length = 100)
    private String coinId;

    @Column(name = "coin_name", nullable = false, length = 150)
    private String coinName;

    @Column(name = "coin_symbol", length = 50)
    private String coinSymbol;

    @Column(nullable = false, precision = 28, scale = 12)
    private BigDecimal quantity = BigDecimal.ZERO;

    // average buy price (INR)
    @Column(name = "avg_buy_price", precision = 28, scale = 8)
    private BigDecimal avgBuyPrice = BigDecimal.ZERO;

    @Column(name = "total_invested", precision = 28, scale = 8)
    private BigDecimal totalInvested = BigDecimal.ZERO;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public PortfolioEntry() {}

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

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public BigDecimal getAvgBuyPrice() { return avgBuyPrice; }
    public void setAvgBuyPrice(BigDecimal avgBuyPrice) { this.avgBuyPrice = avgBuyPrice; }

    public BigDecimal getTotalInvested() { return totalInvested; }
    public void setTotalInvested(BigDecimal totalInvested) { this.totalInvested = totalInvested; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
