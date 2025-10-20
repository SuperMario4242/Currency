package com.javamastery.currency.adapter;

import static com.javamastery.currency.model.ExternalExchangeProvider.OPEN_EXCHANGE;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.javamastery.currency.dto.OpenExchangeClientResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OpenExchangeResponseAdapterTest {

  @Test
  void shouldReturnOpenExchangeResponseAdapter() {
    Map<String, BigDecimal> rates = new HashMap<>();
    rates.put("USD", BigDecimal.valueOf(100.0));
    rates.put("EUR", BigDecimal.valueOf(200.0));
    rates.put("GBP", BigDecimal.valueOf(300.0));
    rates.put("JPY", BigDecimal.valueOf(400.0));

    Map<Currency, BigDecimal> expectedRates = new HashMap<>();
    expectedRates.put(Currency.getInstance("USD"), BigDecimal.valueOf(100.0));
    expectedRates.put(Currency.getInstance("EUR"), BigDecimal.valueOf(200.0));
    expectedRates.put(Currency.getInstance("GBP"), BigDecimal.valueOf(300.0));
    expectedRates.put(Currency.getInstance("JPY"), BigDecimal.valueOf(400.0));

    OpenExchangeClientResponse openExchangeClientResponse = OpenExchangeClientResponse.builder()
        .base("USD")
        .timestamp(1757944841)
        .rates(rates)
        .build();

    OpenExchangeResponseAdapter openExchangeResponseAdapter = new OpenExchangeResponseAdapter(
        openExchangeClientResponse);

    assertThat(openExchangeResponseAdapter.base()).isEqualTo(Currency.getInstance("USD"));
    assertThat(openExchangeResponseAdapter.date()).isEqualTo(
        LocalDateTime.ofInstant(Instant.ofEpochSecond(1757944841),ZoneId.systemDefault()));
    assertThat(openExchangeResponseAdapter.rates()).isEqualTo(expectedRates);
    assertThat(openExchangeResponseAdapter.provider()).isEqualTo(OPEN_EXCHANGE);

  }
}
