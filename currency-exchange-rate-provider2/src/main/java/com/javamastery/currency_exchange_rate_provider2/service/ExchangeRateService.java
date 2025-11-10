package com.javamastery.currency_exchange_rate_provider2.service;

import static java.util.stream.Collectors.toMap;

import com.javamastery.currency_exchange_rate_provider2.dto.ExchangeRateDto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;

@Service
public class ExchangeRateService {

  private static final BigDecimal MIN_RATE = BigDecimal.valueOf(0.01);
  private static final BigDecimal MAX_RATE = BigDecimal.valueOf(100);
  private static final int SCALE = 10;

  public ExchangeRateDto getExchangeRate(Currency baseCurrency, List<Currency> currencies) {

    Map<Currency, BigDecimal> exchangeRates = currencies.stream()
        .collect(
            toMap(currency -> currency,
                currency ->{
                  if(currency.equals(baseCurrency)) return BigDecimal.ONE;
                  return randomBigDecimal();
                }));

    return ExchangeRateDto.builder()
        .baseCurrency(baseCurrency)
        .exchangeRate(exchangeRates)
        .date(LocalDateTime.now())
        .build();
  }

  private static BigDecimal randomBigDecimal() {
    BigDecimal randomValue = MIN_RATE.add(
        BigDecimal.valueOf(ThreadLocalRandom.current().nextDouble())
            .multiply(MAX_RATE.subtract(MIN_RATE))
    );
    return randomValue.setScale(SCALE, RoundingMode.HALF_UP);
  }
}
