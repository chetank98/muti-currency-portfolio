package com.kane.multi_currency_portfolio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "portfolios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Portfolio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String ticker;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal totalShares;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal totalInvestmentUsd;

    public Portfolio(String ticker, BigDecimal totalShares, BigDecimal totalInvestmentUsd) {
        this.ticker = ticker;
        this.totalShares = totalShares;
        this.totalInvestmentUsd = totalInvestmentUsd;
    }
}
