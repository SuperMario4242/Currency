package com.javamastery.currency.helper;

import java.util.Currency;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CurrencyHelper {

  public static boolean isValidIsoCurrency(String code) {
    try {
      Currency.getInstance(code);
      return true;
    } catch (IllegalArgumentException e) {
      log.warn("Skipping invalid currency code from Fixer: {}", code);
      return false;
    }
  }
}
