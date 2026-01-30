package com.kane.multi_currency_portfolio.repository;

import com.kane.multi_currency_portfolio.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    Optional<Portfolio> findByTicker(String ticker);

    @Query("SELECT p FROM Portfolio p WHERE p.totalShares > 0")
    List<Portfolio> findAllActivePositions();
}
