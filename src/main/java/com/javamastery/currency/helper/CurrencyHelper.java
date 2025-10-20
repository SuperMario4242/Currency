package com.javamastery.currency.helper;

import java.util.Currency;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CurrencyHelper {

  public static boolean isValidIsoCurrency(String code) {
    try {
      Currency.getInstance(code);
      return true;
    } catch (IllegalArgumentException e) {
      log.warn("Skipping invalid currency code: {}", code);
      return false;
    }
  }


}
