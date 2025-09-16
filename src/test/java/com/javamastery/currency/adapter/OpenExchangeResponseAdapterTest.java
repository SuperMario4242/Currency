package com.javamastery.currency.adapter;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.javamastery.currency.dto.OpenExchangeClientResponse;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OpenExchangeResponseAdapterTest {

  @Test
  void testOpenExchangeResponseAdapter() {
    Map<String,Double> rates = new HashMap<>();
    rates.put("USD",100.0);
    rates.put("EUR",200.0);
    rates.put("GBP",300.0);
    rates.put("JPY",400.0);

    Map<Currency,Double> expectedRates = new HashMap<>();
    expectedRates.put(Currency.getInstance("USD"),100.0);
    expectedRates.put(Currency.getInstance("EUR"),200.0);
    expectedRates.put(Currency.getInstance("GBP"),300.0);
    expectedRates.put(Currency.getInstance("JPY"),400.0);

    OpenExchangeClientResponse openExchangeClientResponse = OpenExchangeClientResponse.builder()
        .base("USD")
        .timestamp(1757944841)
        .rates(rates)
        .build();

    OpenExchangeResponseAdapter openExchangeResponseAdapter = new OpenExchangeResponseAdapter(openExchangeClientResponse);

    assertThat(openExchangeResponseAdapter.base()).isEqualTo(Currency.getInstance("USD"));
    assertThat(openExchangeResponseAdapter.date()).isEqualTo(
        LocalDateTime.ofInstant(Instant.ofEpochSecond(1757944841), ZoneId.of("UTC")));
    assertThat(openExchangeResponseAdapter.rates()).isEqualTo(expectedRates);

  }
}
