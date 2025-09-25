package com.javamastery.currency.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.javamastery.currency.entity.ExchangeRateEntity;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest(properties = {
    "spring.liquibase.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ExchangeRateRepositoryTest {

  @Autowired
  private ExchangeRateRepository exchangeRateRepository;

  @Test
  void shouldFindTopByFromCurrencyAndToCurrencyOrderByTimestampDesc() {
    Currency usd = Currency.getInstance("USD");
    Currency eur = Currency.getInstance("EUR");

    ExchangeRateEntity older = new ExchangeRateEntity(null, eur, usd, BigDecimal.valueOf(1.1),
        Instant.now().minusSeconds(60));
    ExchangeRateEntity newer = new ExchangeRateEntity(null, eur, usd, BigDecimal.valueOf(1.3),
        Instant.now());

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
    Instant now = Instant.now();
    ExchangeRateEntity old = new ExchangeRateEntity(null, eur, usd, BigDecimal.valueOf(1.0),
        now.minusSeconds(3600));
    ExchangeRateEntity recent = new ExchangeRateEntity(null, eur, usd, BigDecimal.valueOf(1.5),
        now.minusSeconds(10));

    exchangeRateRepository.save(old);
    exchangeRateRepository.save(recent);

    Optional<ExchangeRateEntity> result = exchangeRateRepository
        .findFirstByFromCurrencyAndToCurrencyAndTimestampAfter(eur, usd, now.minusSeconds(60));

    assertThat(result).isPresent();
    assertThat(result.get().getRate()).isEqualByComparingTo("1.17");
  }

}
