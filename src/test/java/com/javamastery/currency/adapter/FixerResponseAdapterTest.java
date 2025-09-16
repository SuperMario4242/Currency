package com.javamastery.currency.adapter;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.javamastery.currency.dto.FixerClientResponse;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FixerResponseAdapterTest {

  @Test
  void testFixerResponseAdapter(){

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

    FixerClientResponse fixerClientResponse = FixerClientResponse.builder()
        .success(true)
        .base("USD")
        .timestamp(1757944841)
        .rates(rates)
        .build();

    FixerResponseAdapter fixerResponseAdapter = new FixerResponseAdapter(fixerClientResponse);

    assertThat(fixerResponseAdapter.base()).isEqualTo(Currency.getInstance("USD"));
    assertThat(fixerResponseAdapter.date()).isEqualTo(
        LocalDateTime.ofInstant(Instant.ofEpochSecond(1757944841), ZoneId.of("UTC")));
    assertThat(fixerResponseAdapter.rates()).isEqualTo(expectedRates);
  }

}
