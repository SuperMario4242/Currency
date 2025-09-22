package com.javamastery.currency.service;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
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
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ExchangeRateServiceTest {

  private ExternalClient client1;
  private ExternalClient client2;
  private ExchangeRateService exchangeRateService;

  @BeforeEach
  void setUp() {
    client1 = Mockito.mock(FixerApiClient.class);
    client2 = Mockito.mock(OpenExchangeClient.class);

    exchangeRateService = new ExchangeRateService(List.of(client1, client2));
  }

  @Test
  void shouldChooseMaxExchangeRateAndCalculateCorrectly() {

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

    exchangeRateService.getBestRates();

    ExchangeRate rate = exchangeRateService.getExchangeRate(
        BigDecimal.valueOf(100),
        Currency.getInstance("USD"),
        Currency.getInstance("EUR"));

    assertThat(rate.rate()).isEqualByComparingTo(new BigDecimal("92"));
    assertThat(rate.fromCurrency()).isEqualTo(Currency.getInstance("USD"));
    assertThat(rate.toCurrency()).isEqualTo(Currency.getInstance("EUR"));
  }

}
