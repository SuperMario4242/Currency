package com.javamastery.currency.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Currency;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
class CurrencyServiceTest {

  private CurrencyService currencyService;

  @BeforeEach
  void setUp() {
    currencyService = new CurrencyService();
  }

  @Test
  void shouldReturnListOfCurrenciesWhenApiReturnValidData() {
    List<Currency> result = currencyService.getCurrencies();
    assertThat(result.get(0)).isEqualTo(Currency.getInstance("CAD"));
    assertThat(result.get(1)).isEqualTo(Currency.getInstance("CHF"));
    assertThat(result.get(2)).isEqualTo(Currency.getInstance("EUR"));
    assertThat(result.get(3)).isEqualTo(Currency.getInstance("GBP"));
  }

  @Test
  void shouldReturnCurrencyFromListThatByIndex() {
    String result = currencyService.getCurrencyById(2);
    assertEquals("EUR", result);
  }

  @Test
  void shouldAddCurrencyToListAndReturnLogMessageIfOperationIsValid() {
    String result = currencyService.addCurrency(Currency.getInstance("JPY"));
    assertEquals("Currency JPY added successfully", result);
  }

  @Test
  void shouldDeleteCurrencyFromListAndReturnLogMessageIfOperationIsValid() {
    String result = currencyService.deleteCurrency(Currency.getInstance("GBP"));
    assertEquals("Currency GBP deleted successfully", result);
  }

}
