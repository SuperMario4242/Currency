package com.javamastery.currency.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.javamastery.currency.dto.ExchangeRateTrendResponse;
import com.javamastery.currency.entity.ExchangeRateEntity;
import com.javamastery.currency.exception.ExchangeRateNotAvailableException;
import com.javamastery.currency.exception.UnsupportedCurrenciesException;
import com.javamastery.currency.model.ExternalExchangeProvider;
import com.javamastery.currency.repository.ExchangeRateRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class CurrencyTrendsServiceTest {

  @Mock
  private ExchangeRateRepository exchangeRateRepository;

  @Mock
  private CurrencyCacheService currencyCacheService;

  @Mock
  private CurrencyService currencyService;

  @InjectMocks
  private CurrencyTrendsService currencyTrendsService;

  private Currency usd;
  private Currency gbp;
  private Currency eur;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
    usd = Currency.getInstance("USD");
    gbp = Currency.getInstance("GBP");
    eur = Currency.getInstance("EUR");
  }

  @Test
  void shouldCalculatePercentageChangeWhenTrendDataIsAvailable() {
    ExchangeRateEntity eurToUsdNew = ExchangeRateEntity.builder()
        .fromCurrency(eur)
        .toCurrency(usd)
        .rate(new BigDecimal("1.10"))
        .timestamp(LocalDateTime.now())
        .externalProvider(ExternalExchangeProvider.OPEN_EXCHANGE)
        .build();

    ExchangeRateEntity eurToGbpNew = ExchangeRateEntity.builder()
        .fromCurrency(eur)
        .toCurrency(gbp)
        .rate(new BigDecimal("0.90"))
        .timestamp(LocalDateTime.now())
        .externalProvider(ExternalExchangeProvider.FIXER)
        .build();

    ExchangeRateEntity eurToUsdOld = ExchangeRateEntity.builder()
        .fromCurrency(eur)
        .toCurrency(usd)
        .rate(new BigDecimal("1.00"))
        .timestamp(LocalDateTime.now().minusDays(7))
        .externalProvider(ExternalExchangeProvider.FIXER)
        .build();

    ExchangeRateEntity eurToGbpOld = ExchangeRateEntity.builder()
        .fromCurrency(eur)
        .toCurrency(gbp)
        .rate(new BigDecimal("0.80"))
        .timestamp(LocalDateTime.now().minusDays(7))
        .externalProvider(ExternalExchangeProvider.OPEN_EXCHANGE)
        .build();

    when(currencyService.getCurrencies()).thenReturn(List.of(usd, gbp));
    when(currencyCacheService.getExchangeRate(usd)).thenReturn(eurToUsdNew);
    when(currencyCacheService.getExchangeRate(gbp)).thenReturn(eurToGbpNew);

    when(exchangeRateRepository.findFirstByFromCurrencyAndToCurrencyAndTimestampAfter(
        eq(eur), eq(usd), any(LocalDateTime.class)))
        .thenReturn(Optional.of(eurToUsdOld));

    when(exchangeRateRepository.findFirstByFromCurrencyAndToCurrencyAndTimestampAfter(
        eq(eur), eq(gbp), any(LocalDateTime.class)))
        .thenReturn(Optional.of(eurToGbpOld));

    ExchangeRateTrendResponse response = currencyTrendsService
        .getTrends(usd, gbp, "1D")
        .orElse(null);

    assertThat(response).isNotNull();
    assertThat(response.fromCurrency()).isEqualTo(usd);
    assertThat(response.toCurrency()).isEqualTo(gbp);
    assertThat(response.trendRatePercentage())
        .isEqualByComparingTo("2.2727272800");
  }

  @Test
  void shouldThrowWhenUnsupportedCurrenciesProvided() {
    when(currencyService.getCurrencies()).thenReturn(List.of(usd)); // GBP missing

    assertThatThrownBy(() ->
        currencyTrendsService.getTrends(usd, gbp, "1D")
    ).isInstanceOf(UnsupportedCurrenciesException.class)
        .hasMessageContaining("Given currencies not supported");
  }

  @Test
  void shouldThrowWhenPeriodIsInvalid() {
    when(currencyService.getCurrencies()).thenReturn(List.of(usd, gbp));

    assertThatThrownBy(() ->
        currencyTrendsService.getTrends(usd, gbp, "")
    ).isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Period cannot be null or empty");
  }

  @Test
  void shouldThrowWhenExchangeRateNotAvailable() {
    when(currencyService.getCurrencies()).thenReturn(List.of(usd, gbp));
    when(currencyCacheService.getExchangeRate(usd)).thenReturn(null);
    when(currencyCacheService.getExchangeRate(gbp)).thenReturn(null);

    assertThatThrownBy(() ->
        currencyTrendsService.getTrends(usd, gbp, "1D")
    ).isInstanceOf(ExchangeRateNotAvailableException.class)
        .hasMessageContaining("Exchange rate not available");
  }

  @Test
  void shouldThrowWhenPeriodUnitIsInvalid() {
    when(currencyService.getCurrencies()).thenReturn(List.of(usd, gbp));
    when(currencyCacheService.getExchangeRate(any())).thenReturn(
        ExchangeRateEntity.builder()
            .fromCurrency(eur)
            .toCurrency(usd)
            .rate(BigDecimal.ONE)
            .timestamp(LocalDateTime.now())
            .externalProvider(ExternalExchangeProvider.FIXER)
            .build()
    );

    assertThatThrownBy(() ->
        currencyTrendsService.getTrends(usd, gbp, "5Z") // invalid unit
    ).isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Invalid period unit");
  }

}
