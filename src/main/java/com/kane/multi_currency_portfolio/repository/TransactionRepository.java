package com.kane.multi_currency_portfolio.repository;

import com.kane.multi_currency_portfolio.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByProcessedFalseOrderByTransactionDateAsc();

    List<Transaction> findByTickerOrderByTransactionDateAsc(String ticker);
}
