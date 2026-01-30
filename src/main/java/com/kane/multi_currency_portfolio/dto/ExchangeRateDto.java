package com.kane.multi_currency_portfolio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class ExchangeRateDto {

    private String currency;
    private LocalDate rateDate;
    private BigDecimal rateToUsd;
}