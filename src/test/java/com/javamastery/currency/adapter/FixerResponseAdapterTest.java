package com.javamastery.currency.adapter;

import static com.javamastery.currency.model.ExternalExchangeProvider.FIXER;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.javamastery.currency.dto.FixerClientResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FixerResponseAdapterTest {

  @Test
  void shouldReturnFixerResponseAdapter() {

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

    FixerClientResponse fixerClientResponse = FixerClientResponse.builder()
        .success(true)
        .base("USD")
        .timestamp(1757944841)
        .rates(rates)
        .build();

    FixerResponseAdapter fixerResponseAdapter = new FixerResponseAdapter(fixerClientResponse);

    assertThat(fixerResponseAdapter.base()).isEqualTo(Currency.getInstance("USD"));
    assertThat(fixerResponseAdapter.date()).isEqualTo(
        LocalDateTime.ofInstant(Instant.ofEpochSecond(1757944841), ZoneId.systemDefault()));
    assertThat(fixerResponseAdapter.rates()).isEqualTo(expectedRates);
    assertThat(fixerResponseAdapter.provider()).isEqualTo(FIXER);
  }

}
