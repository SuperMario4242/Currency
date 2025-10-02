package com.javamastery.currency.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.adapter.FixerResponseAdapter;
import com.javamastery.currency.adapter.OpenExchangeResponseAdapter;
import com.javamastery.currency.client.ExternalClient;
import com.javamastery.currency.client.FixerApiClient;
import com.javamastery.currency.client.OpenExchangeClient;
import com.javamastery.currency.dto.ExchangeRate;
import com.javamastery.currency.dto.FixerClientResponse;
import com.javamastery.currency.dto.OpenExchangeClientResponse;
import com.javamastery.currency.entity.ExchangeRateEntity;
import com.javamastery.currency.model.ExternalExchangeProvider;
import com.javamastery.currency.repository.ExchangeRateRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class ExchangeRateServiceTest {

  private ExchangeRateRepository exchangeRateRepository;
  private CurrencyCacheService currencyCacheService;
  private ExternalClient client1;
  private ExternalClient client2;

  private ExchangeRateService exchangeRateService;

  private Currency usd;
  private Currency eur;

  @BeforeEach
  void setUp() {
    exchangeRateRepository = mock(ExchangeRateRepository.class);
    currencyCacheService = mock(CurrencyCacheService.class);
    client1 = Mockito.mock(FixerApiClient.class);
    client2 = Mockito.mock(OpenExchangeClient.class);

    exchangeRateService = new ExchangeRateService(
        List.of(client1, client2),
        exchangeRateRepository,
        currencyCacheService
    );
     usd = Currency.getInstance("USD");
     eur = Currency.getInstance("EUR");
  }

  @Test
  void shouldConvertAmountCorrectlyWhenExchangeRatesAreAvailable() {
    ExchangeRateEntity usdEntity = new ExchangeRateEntity(1L, eur, usd, BigDecimal.valueOf(1.2),
        LocalDateTime.now(), ExternalExchangeProvider.FIXER);
    ExchangeRateEntity eurEntity = new ExchangeRateEntity(2L, eur, eur, BigDecimal.ONE,
        LocalDateTime.now(),ExternalExchangeProvider.FIXER);

    when(currencyCacheService.getExchangeRate(usd)).thenReturn(usdEntity);
    when(currencyCacheService.getExchangeRate(eur)).thenReturn(eurEntity);

    ExchangeRate result = exchangeRateService.getExchangeRate(BigDecimal.valueOf(100), usd, eur);

    assertThat(result.rate()).isEqualByComparingTo("83.33");
  }

  @Test
  void shouldThrowExceptionWhenExchangeRateIsMissing() {

    when(currencyCacheService.getExchangeRate(usd)).thenReturn(null);

    assertThatThrownBy(() ->
        exchangeRateService.getExchangeRate(BigDecimal.TEN, usd, eur)
    ).isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("not available");
  }

  @Test
  void shouldPickMaxRateWhenMultipleClientResponsesAvailable() {
    FixerClientResponse fixerClientResponse = FixerClientResponse.builder()
        .success(true)
        .base("USD")
        .timestamp(1758219987)
        .rates(Map.of("EUR", new BigDecimal("0.92"), "GBP", new BigDecimal("0.76")))
        .build();

    CurrencyResponseAdapter response1 = new FixerResponseAdapter(fixerClientResponse);

    OpenExchangeClientResponse openExchangeClientResponse = OpenExchangeClientResponse.builder()
        .base("USD")
        .timestamp(1758219987)
        .rates(Map.of("EUR", new BigDecimal("0.92"), "GBP", new BigDecimal("0.76")))
        .build();

    CurrencyResponseAdapter response2 = new OpenExchangeResponseAdapter(openExchangeClientResponse);

    when(client1.getClientResponse()).thenReturn(Optional.of(response1));
    when(client2.getClientResponse()).thenReturn(Optional.of(response2));

    ExchangeRateEntity exchangeRateEntity1 = new ExchangeRateEntity(
        null,
        eur,
        usd,
        BigDecimal.valueOf(1.1),
        LocalDateTime.now(),
        ExternalExchangeProvider.FIXER);

    ExchangeRateEntity exchangeRateEntity2 = new ExchangeRateEntity(
        null,
        eur,
        eur,
        BigDecimal.valueOf(1),
        LocalDateTime.now(),
        ExternalExchangeProvider.FIXER);

    when(currencyCacheService.getExchangeRate(usd))
        .thenReturn(exchangeRateEntity1);
    when(currencyCacheService.getExchangeRate(eur))
        .thenReturn(exchangeRateEntity2);

    exchangeRateService.getBestRates();

    ExchangeRate rate = exchangeRateService.getExchangeRate(
        BigDecimal.valueOf(100),
        usd,
        eur);

    assertThat(rate.rate()).isEqualByComparingTo(new BigDecimal("90.91"));
    assertThat(rate.fromCurrency()).isEqualTo(usd);
    assertThat(rate.toCurrency()).isEqualTo(eur);

  }

  @Test
  void shouldSaveEntitiesWhenSavingExchangeRates() {

    Map<Currency, Map<Currency, BigDecimal>> mockRates = new HashMap<>();
    mockRates.put(eur, Map.of(usd, BigDecimal.valueOf(1.1)));

    exchangeRateService.getBestRates();

    ArgumentCaptor<List<ExchangeRateEntity>> captor = ArgumentCaptor.forClass(List.class);
    verify(exchangeRateRepository).saveAll(captor.capture());
    assertThat(captor.getValue()).hasSize(1);
  }


}
