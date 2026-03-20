package com.javamastery.currency.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.javamastery.currency.entity.ExchangeRateEntity;
import com.javamastery.currency.model.ExternalExchangeProvider;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Currency;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest(properties = {
    "spring.liquibase.enabled=false",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
class ExchangeRateRepositoryTest {

  @Autowired
  private ExchangeRateRepository exchangeRateRepository;

  @Test
  void shouldFindTopByFromCurrencyAndToCurrencyOrderByTimestampDesc() {
    Currency usd = Currency.getInstance("USD");
    Currency eur = Currency.getInstance("EUR");
    LocalDateTime now = LocalDateTime.now();
    ExchangeRateEntity older = ExchangeRateEntity.builder().
        fromCurrency(eur)
        .toCurrency(usd)
        .rate(BigDecimal.valueOf(1.0))
        .timestamp(now.minus(3600, ChronoUnit.DAYS))
        .externalProvider(ExternalExchangeProvider.FIXER)
        .build();

    ExchangeRateEntity newer = ExchangeRateEntity.builder().
        fromCurrency(eur)
        .toCurrency(usd)
        .rate(BigDecimal.valueOf(1.3))
        .timestamp(now.minus(10, ChronoUnit.DAYS))
        .externalProvider(ExternalExchangeProvider.FIXER)
        .build();

    exchangeRateRepository.save(older);
    exchangeRateRepository.save(newer);

    Optional<ExchangeRateEntity> result = exchangeRateRepository.findTopByFromCurrencyAndToCurrencyOrderByTimestampDesc(
        eur, usd);

    assertThat(result).isPresent();
    assertThat(result.get().getRate()).isEqualByComparingTo("1.3");
  }

  @Test
  void shouldFindByFromCurrencyAndToCurrencyAndTimestampAfter() {

    Currency usd = Currency.getInstance("USD");
    Currency eur = Currency.getInstance("EUR");
    LocalDateTime now = LocalDateTime.now();

    ExchangeRateEntity old = ExchangeRateEntity.builder().
        fromCurrency(eur)
        .toCurrency(usd)
        .rate(BigDecimal.valueOf(1.0))
        .timestamp(now.minus(3600, ChronoUnit.DAYS))
        .externalProvider(ExternalExchangeProvider.FIXER)
        .build();

    ExchangeRateEntity recent = ExchangeRateEntity.builder().
        fromCurrency(eur)
        .toCurrency(usd)
        .rate(BigDecimal.valueOf(1.5))
        .timestamp(now.minus(10, ChronoUnit.DAYS))
        .externalProvider(ExternalExchangeProvider.FIXER)
        .build();

    exchangeRateRepository.save(old);
    exchangeRateRepository.save(recent);

    Optional<ExchangeRateEntity> result = exchangeRateRepository
        .findFirstByFromCurrencyAndToCurrencyAndTimestampAfter(eur, usd, now.minus(60, ChronoUnit.DAYS));

    assertThat(result).isPresent();
    assertThat(result.get().getRate()).isEqualByComparingTo("1.5");
  }

}
