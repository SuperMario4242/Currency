package com.javamastery.currency.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.javamastery.currency.entity.CurrencyEntity;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.List;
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
class CurrencyRepositoryTest {

  @Autowired
  private CurrencyRepository currencyRepository;

  @Test
  void shouldCheckIfCurrenciesExistByList() {

    CurrencyEntity usd = new CurrencyEntity();
    usd.setCurrency(Currency.getInstance("USD"));
    usd.setCreatedAt(LocalDateTime.now());

    CurrencyEntity eur = new CurrencyEntity();
    eur.setCurrency(Currency.getInstance("EUR"));
    eur.setCreatedAt(LocalDateTime.now());

    currencyRepository.saveAll(List.of(usd, eur));

    boolean exists = currencyRepository.existsByCurrencyIn(
        List.of(Currency.getInstance("USD"), Currency.getInstance("JPY"))
    );

    assertThat(exists).isTrue();
  }

  @Test
  void shouldDeleteAllByCurrencies() {

    CurrencyEntity usd = new CurrencyEntity();
    usd.setCurrency(Currency.getInstance("USD"));
    usd.setCreatedAt(LocalDateTime.now());

    CurrencyEntity eur = new CurrencyEntity();
    eur.setCurrency(Currency.getInstance("EUR"));
    eur.setCreatedAt(LocalDateTime.now());

    currencyRepository.saveAll(List.of(usd, eur));

    currencyRepository.deleteAllByCurrencyIn(List.of(Currency.getInstance("USD")));

    boolean existsUsd = currencyRepository.existsByCurrencyIn(List.of(Currency.getInstance("USD")));
    boolean existsEur = currencyRepository.existsByCurrencyIn(List.of(Currency.getInstance("EUR")));

    assertThat(existsUsd).isFalse();
    assertThat(existsEur).isTrue();
  }

}
