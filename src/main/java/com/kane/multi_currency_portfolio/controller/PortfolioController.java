package com.kane.multi_currency_portfolio.controller;

import com.kane.multi_currency_portfolio.dto.ExchangeRateDto;
import com.kane.multi_currency_portfolio.dto.PortfolioReportDto;
import com.kane.multi_currency_portfolio.dto.TransactionDto;
import com.kane.multi_currency_portfolio.entity.ExchangeRate;
import com.kane.multi_currency_portfolio.entity.Portfolio;
import com.kane.multi_currency_portfolio.repository.ExchangeRateRepository;
import com.kane.multi_currency_portfolio.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final ExchangeRateRepository exchangeRateRepository;

    @PostMapping("/transactions")
    public ResponseEntity<String> addTransaction(@RequestBody TransactionDto dto) {
        portfolioService.addTransaction(dto);
        return ResponseEntity.ok("Transaction added successfully");
    }

    @PostMapping("/transactions/batch")
    public ResponseEntity<String> addTransactionsBatch(@RequestBody List<TransactionDto> dtos) {
        dtos.forEach(portfolioService::addTransaction);
        return ResponseEntity.ok(dtos.size() + " transactions added successfully");
    }

    @PostMapping("/process")
    public ResponseEntity<String> processTransactions() {
        portfolioService.processTransactions();
        return ResponseEntity.ok("Transactions processed successfully");
    }

    @GetMapping("/report")
    public ResponseEntity<List<PortfolioReportDto>> getReport() {
        return ResponseEntity.ok(portfolioService.generateReport());
    }

    @GetMapping("/all")
    public ResponseEntity<List<Portfolio>> getAllPortfolios() {
        return ResponseEntity.ok(portfolioService.getAllPortfolios());
    }

    @PostMapping("/exchange-rates")
    public ResponseEntity<String> addExchangeRate(@RequestBody ExchangeRateDto dto) {
        ExchangeRate rate = new ExchangeRate(
                dto.getCurrency(),
                dto.getRateDate(),
                dto.getRateToUsd()
        );
        exchangeRateRepository.save(rate);
        return ResponseEntity.ok("Exchange rate added successfully");
    }

    @PostMapping("/exchange-rates/batch")
    public ResponseEntity<String> addExchangeRatesBatch(@RequestBody List<ExchangeRateDto> dtos) {
        dtos.forEach(dto -> {
            ExchangeRate rate = new ExchangeRate(
                    dto.getCurrency(),
                    dto.getRateDate(),
                    dto.getRateToUsd()
            );
            exchangeRateRepository.save(rate);
        });
        return ResponseEntity.ok(dtos.size() + " exchange rates added successfully");
    }

    @GetMapping("/exchange-rates")
    public ResponseEntity<List<ExchangeRate>> getAllExchangeRates() {
        return ResponseEntity.ok(exchangeRateRepository.findAll());
    }
}
