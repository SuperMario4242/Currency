package com.javamastery.currency.helper;

import java.time.LocalDateTime;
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

  public static LocalDateTime parsePeriod(String period, LocalDateTime endTime) {
    long periodTime = Long.parseLong(period.substring(0, period.length() - 1));
    if (period.endsWith("H")) {
      return endTime.minusHours(periodTime);
    } else if (period.endsWith("D")) {
      return endTime.minusDays(periodTime);
    } else if (period.endsWith("M")) {
      return endTime.minusMonths(periodTime);
    } else if (period.endsWith("Y")) {
      return endTime.minusYears(periodTime);
    }
    throw new IllegalArgumentException("Invalid period format: " + period);
  }
}
