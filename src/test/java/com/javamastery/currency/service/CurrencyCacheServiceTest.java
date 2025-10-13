package com.javamastery.currency.service;

import com.javamastery.currency.entity.ExchangeRateEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Currency;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CurrencyCacheServiceTest {

  private RedisTemplate<String, ExchangeRateEntity> redisTemplate;
  private ValueOperations<String, ExchangeRateEntity> valueOperations;
  private CurrencyCacheService currencyCacheService;

  @BeforeEach
  void setUp() {
    redisTemplate = mock(RedisTemplate.class);
    valueOperations = mock(ValueOperations.class);
    when(redisTemplate.opsForValue()).thenReturn(valueOperations);

    currencyCacheService = new CurrencyCacheService(redisTemplate);
  }

  @Test
  void shouldSaveExchangeRate() {
    ExchangeRateEntity entity = new ExchangeRateEntity();
    entity.setToCurrency(Currency.getInstance("USD"));

    currencyCacheService.saveExchangeRate(entity);

    verify(valueOperations).set("exchangeRate:EUR:USD", entity);
  }

  @Test
  void shouldGetExchangeRate() {
    ExchangeRateEntity entity = new ExchangeRateEntity();
    entity.setToCurrency(Currency.getInstance("USD"));

    when(valueOperations.get("exchangeRate:EUR:USD")).thenReturn(entity);

    ExchangeRateEntity result = currencyCacheService.getExchangeRate(Currency.getInstance("USD"));

    assertThat(result).isEqualTo(entity);
  }

  @Test
  void shouldDeleteExchangeRate() {
    ExchangeRateEntity entity = new ExchangeRateEntity();
    entity.setToCurrency(Currency.getInstance("USD"));

    currencyCacheService.deleteExchangeRate(entity);

    verify(redisTemplate).delete("exchangeRate:EUR:USD");
  }

  @Test
  void shouldGetAllExchangeRates() {
    Set<String> keys = Set.of("exchangeRate:EUR:USD", "exchangeRate:EUR:EUR");

    ExchangeRateEntity usd = new ExchangeRateEntity();
    usd.setToCurrency(Currency.getInstance("USD"));

    ExchangeRateEntity eur = new ExchangeRateEntity();
    eur.setToCurrency(Currency.getInstance("EUR"));

    when(redisTemplate.keys("exchangeRate:EUR:")).thenReturn(keys);
    when(valueOperations.get("exchangeRate:EUR:USD")).thenReturn(usd);
    when(valueOperations.get("exchangeRate:EUR:EUR")).thenReturn(eur);

    List<ExchangeRateEntity> results = currencyCacheService.getExchangeRates();

    assertThat(results).containsExactlyInAnyOrder(usd, eur);
  }

}
