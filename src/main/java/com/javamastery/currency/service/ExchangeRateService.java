package com.javamastery.currency.service;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.client.ExternalClient;
import com.javamastery.currency.dto.ExchangeRate;
import com.javamastery.currency.entity.ExchangeRateEntity;
import com.javamastery.currency.exception.ExchangeRateNotAvailableException;
import com.javamastery.currency.exception.UnsupportedCurrenciesException;
import com.javamastery.currency.helper.LoggingHelper;
import com.javamastery.currency.repository.ExchangeRateRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateService {

  private static final int RATE_SCALE = 10;
  private static final Currency CANONICAL_BASE = Currency.getInstance("EUR");

  private final List<ExternalClient> externalClients;
  private final ExchangeRateRepository exchangeRateRepository;
  private final CurrencyCacheService currencyCacheService;
  private final CurrencyService currencyService;

  @Scheduled(fixedRate = 3600000)
  public boolean fetchBestRates() {
    List<ExchangeRateEntity> exchangeRateEntities = getBestEurExchangeRate();
    if (exchangeRateEntities.isEmpty()) {
      return false;
    }
    saveExchangeRates(exchangeRateEntities);
    return true;
  }

  public Optional<ExchangeRate> getExchangeRate(BigDecimal amount, Currency fromCurrency,
      Currency toCurrency) {

    List<Currency> supportedCurrencies = currencyService.getCurrencies();
    if (!new HashSet<>(supportedCurrencies).containsAll(List.of(fromCurrency, toCurrency))) {
      throw new UnsupportedCurrenciesException("Given currencies not supported, supported currencies: " + supportedCurrencies );
    }

    ExchangeRateEntity fromCurrencyEntity = currencyCacheService.getExchangeRate(fromCurrency);

    ExchangeRateEntity toCurrencyEntity = currencyCacheService.getExchangeRate(toCurrency);

    if (fromCurrencyEntity == null || toCurrencyEntity == null) {
      throw new ExchangeRateNotAvailableException("Exchange rate not available for given currencies");
    }

    BigDecimal fromRate = fromCurrencyEntity.getRate();
    BigDecimal toRate = toCurrencyEntity.getRate();

    BigDecimal conversionRate = toRate.divide(fromRate, RATE_SCALE, RoundingMode.HALF_UP);

    BigDecimal rate = amount.multiply(conversionRate)
        .setScale(toCurrency.getDefaultFractionDigits(), RoundingMode.HALF_UP);

    return Optional.ofNullable(
        ExchangeRate
        .builder()
        .amount(amount)
        .fromCurrency(fromCurrency)
        .toCurrency(toCurrency)
        .rate(rate)
        .build());
  }

  public List<ExchangeRateEntity> getBestEurExchangeRate() {
    log.info(
        "Method {} as CurrencyResponseAdapter and inserts into List of ExchangeRateEntity with best rates",
        LoggingHelper.getCurrentMethod());
    List<ExchangeRateEntity> allRates = externalClients.stream()
        .map(ExternalClient::getClientResponse)
        .flatMap(Optional::stream)
        .flatMap(this::mapToExchangeRateEntities)
        .toList();

    Map<Currency, ExchangeRateEntity> bestRates = allRates.stream()
        .collect(groupingBy(
            ExchangeRateEntity::getToCurrency,
            collectingAndThen(
                toList(),
                list -> list.stream()
                    .max(comparing(rate -> normalizeToCanonical(rate, allRates)))
                    .orElseThrow(
                        () -> new ExchangeRateNotAvailableException("Empty rate list during best rate"))
            )
        ));

    return bestRates.entrySet().stream()
        .map(entry ->
          getExchangeRateEntity(entry, allRates)
        )
        .toList();
  }

  public void saveExchangeRates(List<ExchangeRateEntity> exchangeRates) {
    exchangeRateRepository.saveAll(exchangeRates);
    exchangeRates.forEach(currencyCacheService::saveExchangeRate);
  }

  private Stream<ExchangeRateEntity> mapToExchangeRateEntities(CurrencyResponseAdapter response) {
    return response.rates().entrySet().stream()
        .map(entry ->
          getExchangeRateEntity(response, entry)
        );
  }

  private BigDecimal normalizeToCanonical(ExchangeRateEntity rate,
      List<ExchangeRateEntity> allRates) {
    if (rate.getFromCurrency().equals(CANONICAL_BASE)) {
      return rate.getRate();
    }

    return allRates.stream()
        .filter(r -> r.getFromCurrency().equals(rate.getFromCurrency()) &&
            r.getToCurrency().equals(CANONICAL_BASE) &&
            r.getExternalProvider().equals(rate.getExternalProvider()))
        .findFirst()
        .map(r -> rate.getRate()
            .divide(r.getRate(), RATE_SCALE, RoundingMode.HALF_UP))
        .orElseThrow(() -> new IllegalStateException(
            "Missing conversion path from " + rate.getFromCurrency() + " to " + CANONICAL_BASE));
  }

  private ExchangeRateEntity getExchangeRateEntity(Entry<Currency, ExchangeRateEntity> entry,
      List<ExchangeRateEntity> allRates) {
    ExchangeRateEntity best = entry.getValue();
    return ExchangeRateEntity.builder()
        .fromCurrency(CANONICAL_BASE)
        .toCurrency(entry.getKey())
        .rate(normalizeToCanonical(best, allRates).setScale(
            entry.getKey().getDefaultFractionDigits(), RoundingMode.HALF_UP))
        .timestamp(best.getTimestamp())
        .externalProvider(best.getExternalProvider())
        .build();
  }

  private static ExchangeRateEntity getExchangeRateEntity(CurrencyResponseAdapter response,
      Entry<Currency, BigDecimal> entry) {
    return ExchangeRateEntity.builder()
        .fromCurrency(response.base())
        .toCurrency(entry.getKey())
        .rate(entry.getValue())
        .timestamp(response.date())
        .externalProvider(response.provider())
        .build();
  }
  
}
