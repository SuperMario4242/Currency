package com.javamastery.currency.service;

import com.javamastery.currency.dto.ExchangeRateTrendResponse;
import com.javamastery.currency.entity.ExchangeRateEntity;
import com.javamastery.currency.exception.ExchangeRateNotAvailableException;
import com.javamastery.currency.exception.UnsupportedCurrenciesException;
import com.javamastery.currency.repository.ExchangeRateRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrencyTrendsService {

  private static final int RATE_SCALE = 10;
  private static final Currency CANONICAL_BASE = Currency.getInstance("EUR");
  private static final Map<Character, ChronoUnit> UNIT_MAP = Map.of(
      'H', ChronoUnit.HOURS,
      'D', ChronoUnit.DAYS,
      'M', ChronoUnit.MONTHS,
      'Y', ChronoUnit.YEARS
  );
  private final ExchangeRateRepository exchangeRateRepository;

  private final CurrencyCacheService currencyCacheService;

  private final CurrencyService currencyService;

  public Optional<ExchangeRateTrendResponse> getTrends(Currency fromCurrency, Currency toCurrency,
      String period) {

    List<Currency> supportedCurrencies = currencyService.getCurrencies();
    if (!supportedCurrencies.containsAll(List.of(fromCurrency, toCurrency))) {
      throw new UnsupportedCurrenciesException("Given currencies not supported, supported currencies: " + supportedCurrencies );
    }

    if (period == null || period.isBlank()) {
      throw new IllegalArgumentException("Period cannot be null or empty");
    }

    ExchangeRateEntity fromCurrencyEntity = currencyCacheService.getExchangeRate(fromCurrency);

    ExchangeRateEntity toCurrencyEntity = currencyCacheService.getExchangeRate(toCurrency);

    BigDecimal lastConversionRate = getConversionRate(fromCurrencyEntity, toCurrencyEntity);

    LocalDateTime end = LocalDateTime.now();

    LocalDateTime start = getLocalDateTime(period, end);

    ExchangeRateEntity fromCurrencyExchangeRateEntity =
        exchangeRateRepository.findFirstByFromCurrencyAndToCurrencyAndTimestampAfter(
            CANONICAL_BASE, fromCurrency, start).orElse(null);

    ExchangeRateEntity toCurrencyExchangeRateEntity =
        exchangeRateRepository.findFirstByFromCurrencyAndToCurrencyAndTimestampAfter(
            CANONICAL_BASE, toCurrency, start).orElse(null);

    BigDecimal oldConversionRate = getConversionRate(fromCurrencyExchangeRateEntity,
        toCurrencyExchangeRateEntity);

    BigDecimal percentageChange = lastConversionRate
        .subtract(oldConversionRate)
        .divide(oldConversionRate, RATE_SCALE, RoundingMode.HALF_UP)
        .multiply(BigDecimal.valueOf(100));

    return Optional.ofNullable(ExchangeRateTrendResponse.builder()
        .fromCurrency(fromCurrency)
        .toCurrency(toCurrency)
        .period(period)
        .lastRate(lastConversionRate)
        .oldRate(oldConversionRate)
        .lastTimestamp(fromCurrencyEntity.getTimestamp())
        .oldTimestamp(fromCurrencyExchangeRateEntity.getTimestamp())
        .trendRatePercentage(percentageChange).build());

  }

  private static LocalDateTime getLocalDateTime(String period, LocalDateTime end) {
    return end.minus(
        period.substring(0, period.length() - 1).isEmpty() ? 1 : Long.parseLong(period.substring(0, period.length() - 1)),
        Optional.ofNullable(UNIT_MAP.get(period.charAt(period.length() - 1)))
            .orElseThrow(() -> new IllegalArgumentException("Invalid period unit: " + period.charAt(period.length() - 1) + " you can only use these: H,D,M,Y")
    ));
  }

  private static BigDecimal getConversionRate(ExchangeRateEntity fromCurrencyEntity,
      ExchangeRateEntity toCurrencyEntity) {

    if (fromCurrencyEntity == null || toCurrencyEntity == null) {
      throw new ExchangeRateNotAvailableException("Exchange rate not available for given currencies");
    }

    BigDecimal fromRate = fromCurrencyEntity.getRate();
    BigDecimal toRate = toCurrencyEntity.getRate();

    return toRate.divide(fromRate, RATE_SCALE, RoundingMode.HALF_UP);
  }

}
