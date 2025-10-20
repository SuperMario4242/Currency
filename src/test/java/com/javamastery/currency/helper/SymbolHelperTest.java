package com.javamastery.currency.helper;

import com.javamastery.currency.service.CurrencyService;
import org.junit.jupiter.api.Test;

import java.util.Currency;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SymbolHelperTest {


  @Test
  void getSymbols_shouldReturnCommaSeparatedCurrencyCodes() {
    CurrencyService currencyService = mock(CurrencyService.class);
    when(currencyService.getCurrencies()).thenReturn(List.of(
        Currency.getInstance("USD"),
        Currency.getInstance("EUR"),
        Currency.getInstance("JPY")
    ));

    String result = SymbolHelper.getSymbols(currencyService);

    assertEquals("USD,EUR,JPY", result);
    verify(currencyService, times(1)).getCurrencies();
  }

  @Test
  void getSymbols_shouldReturnEmptyStringWhenNoCurrencies() {
    CurrencyService currencyService = mock(CurrencyService.class);
    when(currencyService.getCurrencies()).thenReturn(List.of());

    String result = SymbolHelper.getSymbols(currencyService);
    assertEquals("", result);
    verify(currencyService, times(1)).getCurrencies();
  }
}
