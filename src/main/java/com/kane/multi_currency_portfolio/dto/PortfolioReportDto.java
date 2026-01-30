package com.kane.multi_currency_portfolio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioReportDto {

    private String ticker;
    private BigDecimal totalShares;
    private BigDecimal totalInvestmentUsd;
}
