package com.javamastery.currency.service;

import com.javamastery.currency.entity.ExchangeRateEntity;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrencyCacheService {

  private static final String EXCHANGE_RATE_KEY = "exchangeRate:EUR:";
  private final RedisTemplate<String, ExchangeRateEntity> redisTemplate;

  public List<ExchangeRateEntity> getExchangeRates() {
    return Optional.of(redisTemplate.keys(EXCHANGE_RATE_KEY))
        .orElseGet(Set::of)
        .stream()
        .map(key -> redisTemplate.opsForValue().get(key))
        .toList();
  }

  public ExchangeRateEntity getExchangeRate(Currency currency) {
    return redisTemplate.opsForValue().get(EXCHANGE_RATE_KEY + currency.getCurrencyCode());
  }

  public void saveExchangeRate(ExchangeRateEntity exchangeRate) {
    redisTemplate.opsForValue()
        .set(EXCHANGE_RATE_KEY + exchangeRate.getToCurrency(), exchangeRate);
  }

  public void deleteExchangeRate(ExchangeRateEntity exchangeRate) {
    redisTemplate.delete(EXCHANGE_RATE_KEY + exchangeRate.getToCurrency());
  }

}
