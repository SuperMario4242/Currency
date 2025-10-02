package com.javamastery.currency.service;

import com.javamastery.currency.dto.ExchangeRateTrendResponse;
import com.javamastery.currency.entity.ExchangeRateEntity;
import com.javamastery.currency.helper.CurrencyHelper;
import com.javamastery.currency.repository.ExchangeRateRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Currency;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrencyTrendsService {

  private static final int RATE_SCALE = 10;
  private final ExchangeRateRepository exchangeRateRepository;

  private final CurrencyCacheService currencyCacheService;

  public ExchangeRateTrendResponse getTrends(Currency fromCurrency, Currency toCurrency,
      String period) {

    ExchangeRateEntity fromCurrencyEntity = currencyCacheService.getExchangeRate(fromCurrency);

    ExchangeRateEntity toCurrencyEntity = currencyCacheService.getExchangeRate(toCurrency);

    BigDecimal lastConversionRate = getConversionRate(fromCurrencyEntity, toCurrencyEntity);

    LocalDateTime end = LocalDateTime.now();

    LocalDateTime start = CurrencyHelper.parsePeriod(period, end);

    ExchangeRateEntity fromCurrencyExchangeRateEntity =
        exchangeRateRepository.findFirstByFromCurrencyAndToCurrencyAndTimestampAfter(
            Currency.getInstance("EUR"), fromCurrency, start).orElse(null);

    ExchangeRateEntity toCurrencyExchangeRateEntity =
        exchangeRateRepository.findFirstByFromCurrencyAndToCurrencyAndTimestampAfter(
            Currency.getInstance("EUR"), toCurrency, start).orElse(null);

    BigDecimal oldConversionRate = getConversionRate(fromCurrencyExchangeRateEntity,
        toCurrencyExchangeRateEntity);

    BigDecimal percentageChange = lastConversionRate
        .subtract(oldConversionRate)
        .divide(oldConversionRate, 6, RoundingMode.HALF_UP)
        .multiply(BigDecimal.valueOf(100));

    return ExchangeRateTrendResponse.builder()
        .fromCurrency(fromCurrency)
        .toCurrency(toCurrency)
        .period(period)
        .lastRate(lastConversionRate)
        .oldRate(oldConversionRate)
        .lastTimestamp(fromCurrencyEntity.getTimestamp())
        .oldTimestamp(fromCurrencyExchangeRateEntity.getTimestamp())
        .trendRatePercentage(percentageChange).build();

  }

  private BigDecimal getConversionRate(ExchangeRateEntity fromCurrencyEntity,
      ExchangeRateEntity toCurrencyEntity) {

    if (fromCurrencyEntity == null || toCurrencyEntity == null) {
      throw new IllegalArgumentException("Exchange rate not available for given currencies");
    }

    BigDecimal fromRate = fromCurrencyEntity.getRate();
    BigDecimal toRate = toCurrencyEntity.getRate();

    return toRate.divide(fromRate, RATE_SCALE, RoundingMode.HALF_UP);
  }

}
