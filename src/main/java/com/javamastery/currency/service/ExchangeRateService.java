package com.javamastery.currency.service;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.client.ExternalClient;
import com.javamastery.currency.dto.ExchangeRate;
import com.javamastery.currency.dto.ExchangeRateTrendResponse;
import com.javamastery.currency.entity.ExchangeRateEntity;
import com.javamastery.currency.repository.ExchangeRateRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateService {

  private final List<ExternalClient> externalClients;
  private static final int RATE_SCALE = 10;
  private final ExchangeRateRepository exchangeRateRepository;
  private Map<Currency, Map<Currency, BigDecimal>> bestCurrencies = new HashMap<>();

  private final CurrencyCacheService currencyCacheService;

  @Scheduled(fixedRate = 3600000)
  public void getBestRates() {
    bestCurrencies.clear();
    Currency canonicalBase = Currency.getInstance("EUR");
    bestCurrencies = getExternalClientsResponses().stream()
        .flatMap(response -> {
              Currency apiBase = response.base();

              if (apiBase.equals(canonicalBase)) {
                return response.rates().entrySet().stream()
                    .map(entry -> Map.entry(
                        canonicalBase,
                        Map.entry(entry.getKey(), entry.getValue())
                    ));
              }
              BigDecimal apiBaseToCanonical = response.rates().get(canonicalBase);
              if (apiBaseToCanonical == null) {
                throw new IllegalStateException(
                    "API missing rate for canonical base: " + canonicalBase);
              }

              return response.rates().entrySet().stream()
                  .filter(entry -> !entry.getKey().equals(canonicalBase))
                  .map(entry -> Map.entry(
                      canonicalBase,
                      Map.entry(entry.getKey(),
                          entry.getValue().divide(apiBaseToCanonical, RATE_SCALE, RoundingMode.HALF_UP))
                  ));
            }
        )
        .collect(groupingBy(
            Map.Entry::getKey,
            collectingAndThen(toList(), list ->
                list.stream()
                    .collect(toMap(
                        e -> e.getValue().getKey(),
                        e -> e.getValue().getValue(),
                        BigDecimal::max
                    ))
            )
        ));
    saveExchangeRates();
  }

  public ExchangeRate getExchangeRate(BigDecimal amount, Currency fromCurrency,
      Currency toCurrency) {
    ExchangeRateEntity fromCurrencyEntity = currencyCacheService.getExchangeRate(fromCurrency);

    ExchangeRateEntity toCurrencyEntity = currencyCacheService.getExchangeRate(toCurrency);

    if (fromCurrencyEntity == null || toCurrencyEntity == null) {
      throw new IllegalArgumentException("Exchange rate not available for given currencies");
    }

    BigDecimal fromRate = fromCurrencyEntity.getRate();
    BigDecimal toRate = toCurrencyEntity.getRate();

    BigDecimal conversionRate = toRate.divide(fromRate, RATE_SCALE, RoundingMode.HALF_UP);

    BigDecimal rate = amount.multiply(conversionRate)
        .setScale(toCurrency.getDefaultFractionDigits(), RoundingMode.HALF_UP);

    return ExchangeRate
        .builder()
        .amount(amount)
        .fromCurrency(fromCurrency)
        .toCurrency(toCurrency)
        .rate(rate)
        .build();
  }

  public Set<CurrencyResponseAdapter> getExternalClientsResponses() {
    log.info(
        "class CurrencyService method getExternalClientsResponses as CurrencyResponseAdapter and inserts into Set");
    return externalClients.stream()
        .map(ExternalClient::getClientResponse)
        .flatMap(Optional::stream)
        .collect(toSet());
  }

  public void saveExchangeRates() {
    List<ExchangeRateEntity> exchangeRateEntities = bestCurrencies.entrySet().stream()
        .flatMap(fromEntry -> fromEntry.getValue().entrySet().stream()
            .map(toEntry -> new ExchangeRateEntity(
                null,
                fromEntry.getKey(),
                toEntry.getKey(),
                toEntry.getValue(),
                Instant.now()))
        )
        .toList();

    exchangeRateRepository.saveAll(exchangeRateEntities);

    exchangeRateEntities.forEach(currencyCacheService::saveExchangeRate);
  }

  public ExchangeRateTrendResponse getTrends(Currency fromCurrency, Currency toCurrency,
      String period) {

    ExchangeRateEntity fromCurrencyEntity =
        exchangeRateRepository.findTopByFromCurrencyAndToCurrencyOrderByTimestampDesc(
            Currency.getInstance("EUR"),
            fromCurrency).orElse(null);

    ExchangeRateEntity toCurrencyEntity =
        exchangeRateRepository.findTopByFromCurrencyAndToCurrencyOrderByTimestampDesc(
            Currency.getInstance("EUR"),
            toCurrency).orElse(null);

    BigDecimal lastConversionRate = getConversionRate(fromCurrencyEntity, toCurrencyEntity);

    Instant end = Instant.now();

    Instant start = parsePeriod(period, end);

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

  private Instant parsePeriod(String period, Instant endTime) {
    if (period.endsWith("H")) {
      long hours = Long.parseLong(period.replace("H", ""));
      return endTime.minusSeconds(hours * 3600);
    } else if (period.endsWith("D")) {
      long days = Long.parseLong(period.replace("D", ""));
      return endTime.minusSeconds(days * 86400);
    } else if (period.endsWith("M")) {
      long months = Long.parseLong(period.replace("M", ""));
      return endTime.minusSeconds(months * 30L * 86400); // approx
    } else if (period.endsWith("Y")) {
      long years = Long.parseLong(period.replace("Y", ""));
      return endTime.minusSeconds(years * 365L * 86400); // approx
    }
    throw new IllegalArgumentException("Invalid period format: " + period);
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
