package com.javamastery.currency.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.javamastery.currency.dto.ExchangeRateTrendResponse;
import com.javamastery.currency.entity.ExchangeRateEntity;
import com.javamastery.currency.model.ExternalExchangeProvider;
import com.javamastery.currency.repository.ExchangeRateRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;

class CurrencyTrendsServiceTest {

  private ExchangeRateRepository exchangeRateRepository;

  private CurrencyTrendsService currencyTrendsService;

  @BeforeEach
  void setUp() {
    RedisTemplate<String, ExchangeRateEntity> redisTemplate = mock(RedisTemplate.class);
    CurrencyCacheService currencyCacheService = new CurrencyCacheService(redisTemplate);
    exchangeRateRepository = mock(ExchangeRateRepository.class);
    currencyTrendsService = new CurrencyTrendsService(exchangeRateRepository, currencyCacheService);

  }

  @Test
  void shouldCalculatePercentageChangeWhenTrendDataIsAvailable() {
    Currency fromCurrency = Currency.getInstance("USD");
    Currency toCurrency = Currency.getInstance("GBP");

    Currency baseCurrency = Currency.getInstance("EUR");

    ExchangeRateEntity eurToUsdNew = new ExchangeRateEntity(
        null,
        baseCurrency,
        fromCurrency,
        new BigDecimal("1.10"),
        LocalDateTime.now(),
        ExternalExchangeProvider.OPEN_EXCHANGE);

    ExchangeRateEntity eurToGbpNew = new ExchangeRateEntity(
        null,
        baseCurrency,
        toCurrency,
        new BigDecimal("0.90"),
        LocalDateTime.now(),
        ExternalExchangeProvider.FIXER);

    ExchangeRateEntity eurToUsdOld = new ExchangeRateEntity(
        null,
        baseCurrency,
        fromCurrency,
        new BigDecimal("1.00"),
        LocalDateTime.now().minusDays(7),
        ExternalExchangeProvider.FIXER);

    ExchangeRateEntity eurToGbpOld = new ExchangeRateEntity(
        null,
        baseCurrency,
        toCurrency,
        new BigDecimal("0.80"),
        LocalDateTime.now().minusDays(7),
        ExternalExchangeProvider.OPEN_EXCHANGE);

    when(exchangeRateRepository.findTopByFromCurrencyAndToCurrencyOrderByTimestampDesc(
        baseCurrency, fromCurrency))
        .thenReturn(Optional.of(eurToUsdNew));

    when(exchangeRateRepository.findTopByFromCurrencyAndToCurrencyOrderByTimestampDesc(
        baseCurrency, toCurrency))
        .thenReturn(Optional.of(eurToGbpNew));

    when(exchangeRateRepository.findFirstByFromCurrencyAndToCurrencyAndTimestampAfter(
        eq(baseCurrency), eq(fromCurrency), any(LocalDateTime.class)))
        .thenReturn(Optional.of(eurToUsdOld));

    when(exchangeRateRepository.findFirstByFromCurrencyAndToCurrencyAndTimestampAfter(
        eq(baseCurrency), eq(toCurrency), any(LocalDateTime.class)))
        .thenReturn(Optional.of(eurToGbpOld));

    ExchangeRateTrendResponse response = currencyTrendsService.getTrends(fromCurrency, toCurrency,
        "1H");

    assertThat(response.trendRatePercentage()).isEqualByComparingTo("2.272700");
  }

}
