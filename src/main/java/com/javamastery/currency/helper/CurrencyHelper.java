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
    if (period == null || period.isEmpty()) {
      throw new IllegalArgumentException("Period cannot be null or empty");
    }

    String unit = period.substring(period.length() - 1);
    String numberPart = period.substring(0, period.length() - 1);

    long periodTime = numberPart.isEmpty() ? 1 : Long.parseLong(numberPart);

    return switch (unit) {
      case "H" -> endTime.minusHours(periodTime);
      case "D" -> endTime.minusDays(periodTime);
      case "M" -> endTime.minusMonths(periodTime);
      case "Y" -> endTime.minusYears(periodTime);
      default -> throw new IllegalArgumentException("Invalid period format: " + period);
    };
  }
}
