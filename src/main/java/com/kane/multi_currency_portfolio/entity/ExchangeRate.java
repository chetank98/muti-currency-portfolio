package com.kane.multi_currency_portfolio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "exchange_rates",
        uniqueConstraints = @UniqueConstraint(columnNames = {"currency", "rateDate"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private LocalDate rateDate;

    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal rateToUsd;

    public ExchangeRate(String currency, LocalDate rateDate, BigDecimal rateToUsd) {
        this.currency = currency;
        this.rateDate = rateDate;
        this.rateToUsd = rateToUsd;
    }
}
