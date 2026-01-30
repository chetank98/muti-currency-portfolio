package com.kane.multi_currency_portfolio.service;

import com.kane.multi_currency_portfolio.dto.PortfolioReportDto;
import com.kane.multi_currency_portfolio.dto.TransactionDto;
import com.kane.multi_currency_portfolio.entity.ExchangeRate;
import com.kane.multi_currency_portfolio.entity.Portfolio;
import com.kane.multi_currency_portfolio.entity.Transaction;
import com.kane.multi_currency_portfolio.repository.ExchangeRateRepository;
import com.kane.multi_currency_portfolio.repository.PortfolioRepository;
import com.kane.multi_currency_portfolio.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final TransactionRepository transactionRepository;
    private final ExchangeRateRepository exchangeRateRepository;

    @Transactional
    public void addTransaction(TransactionDto dto) {
        Transaction transaction = new Transaction();
        transaction.setTransactionDate(dto.getTransactionDate());
        transaction.setTicker(dto.getTicker());
        transaction.setType(Transaction.TransactionType.valueOf(dto.getType()));
        transaction.setQuantity(dto.getQuantity());
        transaction.setLocalPrice(dto.getLocalPrice());
        transaction.setCurrency(dto.getCurrency());
        transaction.setProcessed(false);

        transactionRepository.save(transaction);
        log.info("Transaction added: {}", transaction);
    }

    @Transactional
    public void processTransactions() {
        List<Transaction> unprocessedTransactions =
                transactionRepository.findByProcessedFalseOrderByTransactionDateAsc();

        log.info("Processing {} unprocessed transactions", unprocessedTransactions.size());

        for (Transaction transaction : unprocessedTransactions) {
            try {
                processTransaction(transaction);
                transaction.setProcessed(true);
                transactionRepository.save(transaction);
            } catch (Exception e) {
                log.error("Error processing transaction {}: {}", transaction.getId(), e.getMessage());
                transaction.setErrorMessage(e.getMessage());
                transaction.setProcessed(true);
                transactionRepository.save(transaction);
            }
        }
    }

    private void processTransaction(Transaction transaction) {
        BigDecimal exchangeRate = getExchangeRate(
                transaction.getCurrency(),
                transaction.getTransactionDate()
        );

        BigDecimal usdAmount = transaction.getQuantity()
                .multiply(transaction.getLocalPrice())
                .multiply(exchangeRate)
                .setScale(4, RoundingMode.HALF_UP);

        transaction.setUsdAmount(usdAmount);

        Portfolio portfolio = portfolioRepository.findByTicker(transaction.getTicker())
                .orElse(new Portfolio(
                        transaction.getTicker(),
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                ));

        if (transaction.getType() == Transaction.TransactionType.BUY) {
            processBuy(portfolio, transaction);
        } else {
            processSell(portfolio, transaction);
        }

        portfolioRepository.save(portfolio);
        log.info("Portfolio updated for {}: {} shares, ${}",
                portfolio.getTicker(), portfolio.getTotalShares(), portfolio.getTotalInvestmentUsd());
    }

    private void processBuy(Portfolio portfolio, Transaction transaction) {
        portfolio.setTotalShares(
                portfolio.getTotalShares().add(transaction.getQuantity())
        );
        portfolio.setTotalInvestmentUsd(
                portfolio.getTotalInvestmentUsd().add(transaction.getUsdAmount())
        );
    }

    private void processSell(Portfolio portfolio, Transaction transaction) {
        if (portfolio.getTotalShares().compareTo(transaction.getQuantity()) < 0) {
            String errorMsg = String.format(
                    "Short-sell attempt detected for %s: trying to sell %s shares but only %s available",
                    transaction.getTicker(),
                    transaction.getQuantity(),
                    portfolio.getTotalShares()
            );
            log.error(errorMsg);
            throw new IllegalStateException(errorMsg);
        }

        portfolio.setTotalShares(
                portfolio.getTotalShares().subtract(transaction.getQuantity())
        );
        portfolio.setTotalInvestmentUsd(
                portfolio.getTotalInvestmentUsd().subtract(transaction.getUsdAmount())
        );
    }

    private BigDecimal getExchangeRate(String currency, java.time.LocalDate date) {
        if ("USD".equals(currency)) {
            return BigDecimal.ONE;
        }

        Optional<ExchangeRate> rate = exchangeRateRepository.findByCurrencyAndRateDate(currency, date);

        if (rate.isEmpty()) {
            throw new IllegalStateException(
                    String.format("Exchange rate not found for %s on %s", currency, date)
            );
        }

        return rate.get().getRateToUsd();
    }

    public List<PortfolioReportDto> generateReport() {
        return portfolioRepository.findAllActivePositions().stream()
                .map(p -> new PortfolioReportDto(
                        p.getTicker(),
                        p.getTotalShares(),
                        p.getTotalInvestmentUsd()
                ))
                .collect(Collectors.toList());
    }

    public List<Portfolio> getAllPortfolios() {
        return portfolioRepository.findAll();
    }
}
