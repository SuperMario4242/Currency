package com.javamastery.currency.service;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.javamastery.currency.dto.CurrencyResponse;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class CurrencyServiceTest {
  private final CurrencyService service = new CurrencyService();

  @Test
  void testGetCurrencies() {
    CurrencyResponse currencyResponse = service.getCurrencies();

    assertNotNull(currencyResponse);
    assertTrue(currencyResponse.status());
    assertEquals("USD", currencyResponse.base());
    assertEquals(LocalDate.now(), currencyResponse.date());

    Map<String, Double> rates = currencyResponse.rates();
    assertEquals(4, rates.size());
    assertEquals(1.260046, rates.get("CAD"));
    assertEquals(0.933058, rates.get("CHF"));
    assertEquals(0.806942, rates.get("EUR"));
    assertEquals(0.719154, rates.get("GBP"));

    long now = System.currentTimeMillis() / 1000;
    long diff = Math.abs(currencyResponse.timestamps() - now);
    assertTrue(diff < 5, "Timestamp should be close to current time");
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
