package com.javamastery.currency.helper;

import static java.util.stream.Collectors.joining;

import com.javamastery.currency.service.CurrencyService;
import java.util.Currency;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SymbolHelper {
  public static String getSymbols(CurrencyService currencyService) {
    return currencyService.getCurrencies().stream()
        .map(Currency::getCurrencyCode)
        .collect(joining(","));
  }
}
