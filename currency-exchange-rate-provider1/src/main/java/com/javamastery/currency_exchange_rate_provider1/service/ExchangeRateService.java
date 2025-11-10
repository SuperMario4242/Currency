package com.javamastery.currency_exchange_rate_provider1.service;

import com.javamastery.currency_exchange_rate_provider1.dto.ExchangeRateData;
import com.javamastery.currency_exchange_rate_provider1.dto.ExchangeRateDto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;

@Service
public class ExchangeRateService {

  private static final BigDecimal MIN_RATE = BigDecimal.valueOf(0.01);
  private static final BigDecimal MAX_RATE = BigDecimal.valueOf(100);
  private static final int SCALE = 10;

  public ExchangeRateData getExchangeRate(Currency baseCurrency, List<Currency> currencies) {
List<ExchangeRateDto> exchangeRateDtoList = currencies.stream()
        .map(currency -> new ExchangeRateDto(baseCurrency,currency,randomBigDecimal()))
        .toList();
  return new  ExchangeRateData(exchangeRateDtoList);
  }

  private static BigDecimal randomBigDecimal() {
    BigDecimal randomValue = MIN_RATE.add(
        BigDecimal.valueOf(ThreadLocalRandom.current().nextDouble())
            .multiply(MAX_RATE.subtract(MIN_RATE))
    );
    return randomValue.setScale(SCALE, RoundingMode.HALF_UP);
  }
}
