package com.javamastery.currency.service;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.client.ExternalClient;
import com.javamastery.currency.dto.ExchangeRate;
import com.javamastery.currency.entity.ExchangeRateEntity;
import com.javamastery.currency.model.ExternalExchangeProvider;
import com.javamastery.currency.repository.ExchangeRateRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.List;
import java.util.Map;


import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExchangeRateServiceTest {

  @Mock
  private ExchangeRateRepository exchangeRateRepository;

  @Mock
  private CurrencyCacheService currencyCacheService;

  @Mock
  private CurrencyService currencyService;

  @Mock
  private ExternalClient externalClient1;

  @Mock
  private ExternalClient externalClient2;

  @InjectMocks
  private ExchangeRateService exchangeRateService;

  private Currency eur = Currency.getInstance("EUR");
  private Currency usd = Currency.getInstance("USD");

  @BeforeEach
  void setup() {
    exchangeRateService = new ExchangeRateService(
        List.of(externalClient1, externalClient2),
        exchangeRateRepository,
        currencyCacheService,
        currencyService
    );
  }


  @Test
  void shouldReturnConvertedExchangeRate() {
    BigDecimal amount = BigDecimal.valueOf(100);

    ExchangeRateEntity eurEntity = new ExchangeRateEntity();
    eurEntity.setRate(BigDecimal.valueOf(1.0));

    ExchangeRateEntity usdEntity = new ExchangeRateEntity();
    usdEntity.setRate(BigDecimal.valueOf(1.2));

    when(currencyService.getCurrencies()).thenReturn(List.of(eur, usd));
    when(currencyCacheService.getExchangeRate(eur)).thenReturn(eurEntity);
    when(currencyCacheService.getExchangeRate(usd)).thenReturn(usdEntity);

    ExchangeRate result = exchangeRateService.getExchangeRate(amount, eur, usd).orElseThrow();

    BigDecimal expected = amount.multiply(usdEntity.getRate().divide(eurEntity.getRate(), 10, RoundingMode.HALF_UP))
        .setScale(usd.getDefaultFractionDigits(), RoundingMode.HALF_UP);

    assertThat(result.rate()).isEqualByComparingTo(expected);
    assertThat(result.fromCurrency()).isEqualTo(eur);
    assertThat(result.toCurrency()).isEqualTo(usd);
  }

  @Test
  void shouldPickMaxRateWhenMultipleClientResponsesAvailable() {
    LocalDateTime now = LocalDateTime.now();

    CurrencyResponseAdapter adapter1 = mock(CurrencyResponseAdapter.class);
    when(adapter1.base()).thenReturn(eur);
    when(adapter1.rates()).thenReturn(Map.of(usd, BigDecimal.valueOf(1.1)));
    when(adapter1.provider()).thenReturn(ExternalExchangeProvider.FIXER);
    when(adapter1.date()).thenReturn(now);

    CurrencyResponseAdapter adapter2 = mock(CurrencyResponseAdapter.class);
    when(adapter2.base()).thenReturn(eur);
    when(adapter2.rates()).thenReturn(Map.of(usd, BigDecimal.valueOf(1.2)));
    when(adapter2.provider()).thenReturn(ExternalExchangeProvider.OPEN_EXCHANGE);
    when(adapter2.date()).thenReturn(now);

    when(externalClient1.getClientResponse()).thenReturn(Optional.of(adapter1));
    when(externalClient2.getClientResponse()).thenReturn(Optional.of(adapter2));

    List<ExchangeRateEntity> bestRates = exchangeRateService.getBestEurExchangeRate();

    assertThat(bestRates).hasSize(1);
    ExchangeRateEntity best = bestRates.get(0);
    assertThat(best.getToCurrency()).isEqualTo(usd);
    assertThat(best.getRate()).isEqualByComparingTo(BigDecimal.valueOf(1.2));
    assertThat(best.getExternalProvider()).isEqualTo(ExternalExchangeProvider.OPEN_EXCHANGE);
  }

  @Test
  void shouldFetchBestRatesAndSave() {
    CurrencyResponseAdapter adapter = mock(CurrencyResponseAdapter.class);
    when(adapter.base()).thenReturn(eur);
    when(adapter.rates()).thenReturn(Map.of(usd, BigDecimal.valueOf(1.2)));
    when(adapter.provider()).thenReturn(ExternalExchangeProvider.FIXER);
    when(adapter.date()).thenReturn(LocalDateTime.now());

    when(externalClient1.getClientResponse()).thenReturn(Optional.of(adapter));
    when(externalClient2.getClientResponse()).thenReturn(Optional.empty());

    boolean result = exchangeRateService.fetchBestRates();

    assertThat(result).isTrue();
    verify(exchangeRateRepository).saveAll(anyList());
    verify(currencyCacheService, atLeastOnce()).saveExchangeRate(any());
  }

  @Test
  void shouldSaveExchangeRatesToRepositoryAndCache() {
    ExchangeRateEntity entity = new ExchangeRateEntity();
    entity.setToCurrency(usd);

    exchangeRateService.saveExchangeRates(List.of(entity));

    verify(exchangeRateRepository).saveAll(List.of(entity));
    verify(currencyCacheService).saveExchangeRate(entity);
  }
}
