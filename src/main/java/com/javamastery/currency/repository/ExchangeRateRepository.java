package com.javamastery.currency.repository;

import com.javamastery.currency.entity.ExchangeRateEntity;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRateEntity, Long> {

  Optional<ExchangeRateEntity> findTopByFromCurrencyAndToCurrencyOrderByTimestampDesc(
      Currency fromCurrency, Currency toCurrency
  );

  Optional<ExchangeRateEntity> findFirstByFromCurrencyAndToCurrencyAndTimestampAfter(
      Currency fromCurrency, Currency toCurrency, LocalDateTime timestamp);
}
