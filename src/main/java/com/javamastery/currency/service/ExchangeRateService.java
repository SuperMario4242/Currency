package com.javamastery.currency.service;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import com.javamastery.currency.client.ExternalClient;
import com.javamastery.currency.dto.ExchangeRate;
import java.math.BigDecimal;
import java.math.RoundingMode;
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

  private Map<Currency, Map<Currency, BigDecimal>> bestCurrencies = new HashMap<>();
  private final List<ExternalClient> externalClients;

  @Scheduled(fixedRate = 3600000)
  public void getBestRates() {
    bestCurrencies = getExternalClientsResponses().stream()
        .flatMap(response ->
            response.rates().entrySet().stream()
                .map(entry -> Map.entry(
                    response.base(),
                    Map.entry(entry.getKey(), entry.getValue())
                ))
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
  }

  public ExchangeRate getExchangeRate(BigDecimal amount, Currency fromCurrency,
      Currency toCurrency) {

    if (bestCurrencies == null
        || !bestCurrencies.containsKey(fromCurrency)
        || !bestCurrencies.get(fromCurrency).containsKey(toCurrency)) {
      throw new IllegalArgumentException("Exchange rate not available for given currencies");
    }

    BigDecimal rate = amount.multiply(bestCurrencies.get(fromCurrency).get(toCurrency))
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

}
