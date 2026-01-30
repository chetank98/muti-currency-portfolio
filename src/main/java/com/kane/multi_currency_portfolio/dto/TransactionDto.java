package com.kane.multi_currency_portfolio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDto {

    private LocalDate transactionDate;
    private String ticker;
    private String type; // BUY or SELL
    private BigDecimal quantity;
    private BigDecimal localPrice;
    private String currency;
}
