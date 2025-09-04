package com.javamastery.currency.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.javamastery.currency.dto.CurrencyResponse;
import java.time.LocalDate;
import java.util.Currency;

import java.util.Set;
import org.junit.jupiter.api.Test;

public class CurrencyServiceTest {

  private final CurrencyService service = new CurrencyService();

  @Test
  void testGetCurrencies() {
    Set<CurrencyResponse> result = service.getCurrencies();

    assertThat(result).hasSize(1);

    CurrencyResponse response = result.iterator().next();
    assertThat(response.success()).isTrue();
    assertThat(response.base()).isEqualTo(Currency.getInstance("USD"));
    assertThat(response.date()).isEqualTo(LocalDate.of(2025, 9, 4));
    assertThat(response.rates()).containsKeys("CAD", "CHF", "EUR", "GBP");
    assertThat(response.rates().get("CAD")).isEqualTo(1.260046);
    assertThat(response.rates().get("CHF")).isEqualTo(0.933058);
    assertThat(response.rates().get("EUR")).isEqualTo(0.806942);
    assertThat(response.rates().get("GBP")).isEqualTo(0.719154);

    long now = System.currentTimeMillis() / 1000;
    assertThat(response.timestamp()).isLessThanOrEqualTo(now);
  }

  @Test
  void testGetCurrencyById() {
    String result = service.getCurrencyById(5);
    assertEquals("Currency with id: 5", result);
  }

  @Test
  void testAddCurrency() {
    String result = service.addCurrency("JPY");
    assertEquals("Currency JPY added successfully", result);
  }

  @Test
  void testUpdateCurrency() {
    String result = service.updateCurrency("EUR");
    assertEquals("Currency EUR updated successfully", result);
  }

  @Test
  void testDeleteCurrency() {
    String result = service.deleteCurrency("GBP");
    assertEquals("Currency GBP deleted successfully", result);
  }
}
