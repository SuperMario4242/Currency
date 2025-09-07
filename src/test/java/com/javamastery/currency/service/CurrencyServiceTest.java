package com.javamastery.currency.service;

import static com.javamastery.currency.dto.CurrencyEnum.CAD;
import static com.javamastery.currency.dto.CurrencyEnum.CHF;
import static com.javamastery.currency.dto.CurrencyEnum.EUR;
import static com.javamastery.currency.dto.CurrencyEnum.GBP;
import static com.javamastery.currency.dto.CurrencyEnum.JPY;
import static com.javamastery.currency.dto.CurrencyEnum.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.javamastery.currency.dto.CurrencyResponse;
import java.time.LocalDateTime;

import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CurrencyServiceTest {

  private CurrencyService service;

  @BeforeEach
  void setUp() {
    service = new CurrencyService();
  }

  @Test
  void testGetCurrencies() {
    Set<CurrencyResponse> result = service.getCurrencies();

    assertThat(result).hasSize(1);

    CurrencyResponse response = result.iterator().next();
    assertThat(response.success()).isTrue();
    assertThat(response.base()).isEqualTo(USD);
    assertThat(response.date()).isEqualTo(LocalDateTime.of(2025, 9, 5, 14, 30, 45));
    assertThat(response.rates()).containsKeys(CAD, CHF, EUR, GBP);
    assertThat(response.rates().get(CAD)).isEqualTo(1.260046);
    assertThat(response.rates().get(CHF)).isEqualTo(0.933058);
    assertThat(response.rates().get(EUR)).isEqualTo(0.806942);
    assertThat(response.rates().get(GBP)).isEqualTo(0.719154);

  }

  @Test
  void testGetCurrencyById() {
    String result = service.getCurrencyById(5);
    assertEquals("Currency with id: 5", result);
  }

  @Test
  void testAddCurrency() {
    String result = service.addCurrency(JPY);
    assertEquals("Currency JPY added successfully", result);
  }

  @Test
  void testUpdateCurrency() {
    String result = service.updateCurrency(EUR);
    assertEquals("Currency EUR updated successfully", result);
  }

  @Test
  void testDeleteCurrency() {
    String result = service.deleteCurrency(GBP);
    assertEquals("Currency GBP deleted successfully", result);
  }
}
